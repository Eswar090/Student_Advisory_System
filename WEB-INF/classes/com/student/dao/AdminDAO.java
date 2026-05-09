package com.student.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.student.db.DBConnection;

public class AdminDAO {

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<String, Object>();
        stats.put("totalStudents", Integer.valueOf(0));
        stats.put("totalFaculty", Integer.valueOf(0));
        stats.put("overallAverage", Double.valueOf(0));
        stats.put("attendancePct", Double.valueOf(0));
        stats.put("highRiskStudents", Integer.valueOf(0));
        stats.put("backlogs", Integer.valueOf(0));
        stats.put("semesterTrend", new ArrayList<Map<String, Object>>());
        stats.put("sectionPerformance", new ArrayList<Map<String, Object>>());
        stats.put("riskDistribution", createRiskDistribution(0, 0, 0));

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            stats.put("totalStudents", Integer.valueOf(singleInt(con, "SELECT COUNT(*) FROM STUDENTS")));
            stats.put("totalFaculty", Integer.valueOf(singleInt(con, "SELECT COUNT(*) FROM FACULTY")));
            stats.put("overallAverage", Double.valueOf(singleDouble(
                con,
                "SELECT NVL(ROUND(AVG(NVL(AVG_MARKS, 0)), 1), 0) FROM STUDENT_SUMMARY"
            )));
            stats.put("attendancePct", Double.valueOf(singleDouble(
                con,
                "SELECT NVL(ROUND(AVG(NVL(ATTENDANCE_PCT, 0)), 1), 0) FROM STUDENT_SUMMARY"
            )));
            stats.put("backlogs", Integer.valueOf(singleInt(
                con,
                "SELECT COUNT(*) FROM MARKS WHERE UPPER(NVL(GRADE, '')) = 'FAIL' OR ROUND((NVL(INTERNAL, 0) + NVL(EXTERNAL, 0) + NVL(TOTAL, 0)) / 3, 1) < 60"
            )));
            Map<String, Integer> riskDistribution = getRiskDistribution(con);
            stats.put("riskDistribution", riskDistribution);
            stats.put("highRiskStudents", Integer.valueOf(intValue(riskDistribution.get("high"))));
            stats.put("semesterTrend", getSemesterTrend(con));
            stats.put("sectionPerformance", getSectionPerformance(con));
        } catch (Exception e) {
            e.printStackTrace();
            stats.put("error", e.getMessage());
        } finally {
            DBConnection.closeQuietly(con);
        }

        return stats;
    }

    public List<Map<String, Object>> getStudentExplorerRows() {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement(
                "SELECT s.STUDENT_ID, NVL(s.NAME, s.STUDENT_ID) AS STUDENT_NAME, " +
                "NVL(s.SECTION, 'N/A') AS SECTION_NAME, NVL(s.SEMESTER, 0) AS SEMESTER_VALUE, " +
                "NVL(ss.AVG_MARKS, 0) AS AVG_MARKS, NVL(ss.ATTENDANCE_PCT, 0) AS ATTENDANCE_PCT, " +
                "NVL(ss.RISK_LEVEL, '') AS RISK_LEVEL " +
                "FROM STUDENTS s " +
                "LEFT JOIN STUDENT_SUMMARY ss ON ss.STUDENT_ID = s.STUDENT_ID " +
                "ORDER BY s.STUDENT_ID"
            );
            rs = ps.executeQuery();
            while (rs.next()) {
                double avgMarks = rs.getDouble("AVG_MARKS");
                double attendancePct = rs.getDouble("ATTENDANCE_PCT");
                int riskScore = calculateRiskScore(avgMarks, attendancePct);

                Map<String, Object> row = new HashMap<String, Object>();
                row.put("studentId", rs.getString("STUDENT_ID"));
                row.put("name", rs.getString("STUDENT_NAME"));
                row.put("section", formatSectionLabel(rs.getString("SECTION_NAME")));
                row.put("semester", Integer.valueOf(rs.getInt("SEMESTER_VALUE")));
                row.put("gpa", Double.valueOf(roundOneDecimal(avgMarks / 10.0)));
                row.put("attendancePct", Double.valueOf(roundOneDecimal(attendancePct)));
                row.put("riskLevel", normalizeRiskLabel(rs.getString("RISK_LEVEL"), riskScore));
                rows.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }
        return rows;
    }

    public List<Map<String, Object>> getSectionComparisonRows() {
        Map<String, Map<String, Object>> sections = createSectionAccumulator();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement(
                "SELECT NVL(s.SECTION, 'N/A') AS SECTION_NAME, NVL(ss.AVG_MARKS, 0) AS AVG_MARKS, " +
                "NVL(ss.ATTENDANCE_PCT, 0) AS ATTENDANCE_PCT, NVL(ss.RISK_LEVEL, '') AS RISK_LEVEL " +
                "FROM STUDENTS s " +
                "LEFT JOIN STUDENT_SUMMARY ss ON ss.STUDENT_ID = s.STUDENT_ID"
            );
            rs = ps.executeQuery();
            while (rs.next()) {
                String bucket = sectionBucket(rs.getString("SECTION_NAME"));
                if (bucket == null) {
                    continue;
                }

                Map<String, Object> stats = sections.get(bucket);
                int studentCount = intValue(stats.get("studentCount")) + 1;
                double totalGpa = doubleValue(stats.get("totalGpa")) + (rs.getDouble("AVG_MARKS") / 10.0);
                double totalAttendance = doubleValue(stats.get("totalAttendance")) + rs.getDouble("ATTENDANCE_PCT");
                int riskScore = calculateRiskScore(rs.getDouble("AVG_MARKS"), rs.getDouble("ATTENDANCE_PCT"));
                int highRiskCount = intValue(stats.get("highRiskCount"));
                String riskLevel = normalizeRiskLabel(rs.getString("RISK_LEVEL"), riskScore);
                if ("High".equalsIgnoreCase(riskLevel)) {
                    highRiskCount++;
                }

                stats.put("studentCount", Integer.valueOf(studentCount));
                stats.put("totalGpa", Double.valueOf(totalGpa));
                stats.put("totalAttendance", Double.valueOf(totalAttendance));
                stats.put("highRiskCount", Integer.valueOf(highRiskCount));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }

        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        for (String bucket : sections.keySet()) {
            Map<String, Object> stats = sections.get(bucket);
            int studentCount = intValue(stats.get("studentCount"));
            double avgGpa = studentCount == 0 ? 0.0 : roundOneDecimal(doubleValue(stats.get("totalGpa")) / studentCount);
            double avgAttendance = studentCount == 0 ? 0.0 : roundOneDecimal(doubleValue(stats.get("totalAttendance")) / studentCount);
            int highRiskCount = intValue(stats.get("highRiskCount"));

            Map<String, Object> row = new HashMap<String, Object>();
            row.put("sectionKey", bucket);
            row.put("sectionTitle", "Section " + bucket);
            row.put("avgGpa", Double.valueOf(avgGpa));
            row.put("attendancePct", Double.valueOf(avgAttendance));
            row.put("highRiskCount", Integer.valueOf(highRiskCount));
            row.put("studentCount", Integer.valueOf(studentCount));
            rows.add(row);
        }
        return rows;
    }

    public List<Map<String, Object>> getRiskHeatmapRows(int maxSemester) {
        Map<String, Map<Integer, List<Integer>>> scores = new LinkedHashMap<String, Map<Integer, List<Integer>>>();
        String[] sectionKeys = { "A", "B", "C" };
        for (int i = 0; i < sectionKeys.length; i++) {
            Map<Integer, List<Integer>> semesterMap = new LinkedHashMap<Integer, List<Integer>>();
            for (int semester = 1; semester <= maxSemester; semester++) {
                semesterMap.put(Integer.valueOf(semester), new ArrayList<Integer>());
            }
            scores.put(sectionKeys[i], semesterMap);
        }

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement(
                "SELECT NVL(s.SECTION, 'N/A') AS SECTION_NAME, NVL(s.SEMESTER, 0) AS SEMESTER_VALUE, " +
                "NVL(ss.AVG_MARKS, 0) AS AVG_MARKS, NVL(ss.ATTENDANCE_PCT, 0) AS ATTENDANCE_PCT " +
                "FROM STUDENTS s " +
                "LEFT JOIN STUDENT_SUMMARY ss ON ss.STUDENT_ID = s.STUDENT_ID " +
                "WHERE NVL(s.SEMESTER, 0) BETWEEN 1 AND ?"
            );
            ps.setInt(1, maxSemester);
            rs = ps.executeQuery();
            while (rs.next()) {
                String bucket = sectionBucket(rs.getString("SECTION_NAME"));
                int semester = rs.getInt("SEMESTER_VALUE");
                if (bucket == null || semester <= 0 || semester > maxSemester) {
                    continue;
                }
                int riskScore = calculateRiskScore(rs.getDouble("AVG_MARKS"), rs.getDouble("ATTENDANCE_PCT"));
                scores.get(bucket).get(Integer.valueOf(semester)).add(Integer.valueOf(riskScore));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }

        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < sectionKeys.length; i++) {
            String bucket = sectionKeys[i];
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("sectionKey", bucket);
            row.put("sectionTitle", "Section " + bucket);

            List<Map<String, Object>> cells = new ArrayList<Map<String, Object>>();
            for (int semester = 1; semester <= maxSemester; semester++) {
                List<Integer> values = scores.get(bucket).get(Integer.valueOf(semester));
                double averageRisk = 0.0;
                if (values != null && !values.isEmpty()) {
                    double total = 0.0;
                    for (int j = 0; j < values.size(); j++) {
                        total += values.get(j).intValue();
                    }
                    averageRisk = roundOneDecimal(total / values.size());
                }

                Map<String, Object> cell = new HashMap<String, Object>();
                cell.put("semester", Integer.valueOf(semester));
                cell.put("riskPct", Double.valueOf(averageRisk));
                cell.put("riskLevel", normalizeRiskLevel(averageRisk));
                cells.add(cell);
            }

            row.put("cells", cells);
            rows.add(row);
        }
        return rows;
    }

    private int singleInt(Connection con, String sql) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private double singleDouble(Connection con, String sql) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private Map<String, Integer> getRiskDistribution(Connection con) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT " +
                "SUM(CASE WHEN UPPER(NVL(RISK_LEVEL, '')) = 'LOW' THEN 1 ELSE 0 END) AS LOW_COUNT, " +
                "SUM(CASE WHEN UPPER(NVL(RISK_LEVEL, '')) = 'MEDIUM' THEN 1 ELSE 0 END) AS MEDIUM_COUNT, " +
                "SUM(CASE WHEN UPPER(NVL(RISK_LEVEL, '')) = 'HIGH' THEN 1 ELSE 0 END) AS HIGH_COUNT " +
                "FROM STUDENT_SUMMARY"
            );
            rs = ps.executeQuery();
            if (rs.next()) {
                return createRiskDistribution(rs.getInt("LOW_COUNT"), rs.getInt("MEDIUM_COUNT"), rs.getInt("HIGH_COUNT"));
            }
            return createRiskDistribution(0, 0, 0);
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private List<Map<String, Object>> getSemesterTrend(Connection con) throws Exception {
        List<Map<String, Object>> trend = new ArrayList<Map<String, Object>>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT NVL(s.SEMESTER, 0) AS SEMESTER_VALUE, COUNT(*) AS TOTAL_STUDENTS, " +
                "NVL(ROUND(AVG(ss.AVG_MARKS), 1), 0) AS AVG_MARKS " +
                "FROM STUDENTS s " +
                "LEFT JOIN STUDENT_SUMMARY ss ON ss.STUDENT_ID = s.STUDENT_ID " +
                "GROUP BY NVL(s.SEMESTER, 0) " +
                "ORDER BY NVL(s.SEMESTER, 0)"
            );
            rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<String, Object>();
                int semesterValue = rs.getInt("SEMESTER_VALUE");
                row.put("semester", Integer.valueOf(semesterValue));
                row.put("label", semesterValue > 0 ? "Sem " + semesterValue : "Sem");
                row.put("students", Integer.valueOf(rs.getInt("TOTAL_STUDENTS")));
                row.put("avgMarks", Double.valueOf(rs.getDouble("AVG_MARKS")));
                trend.add(row);
            }
            return trend;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private List<Map<String, Object>> getSectionPerformance(Connection con) throws Exception {
        List<Map<String, Object>> sections = new ArrayList<Map<String, Object>>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT NVL(s.SECTION, 'N/A') AS SECTION_NAME, COUNT(*) AS TOTAL_STUDENTS, " +
                "NVL(ROUND(AVG(ss.AVG_MARKS), 1), 0) AS AVG_MARKS, " +
                "NVL(ROUND(AVG(ss.ATTENDANCE_PCT), 1), 0) AS ATTENDANCE_PCT " +
                "FROM STUDENTS s " +
                "LEFT JOIN STUDENT_SUMMARY ss ON ss.STUDENT_ID = s.STUDENT_ID " +
                "GROUP BY NVL(s.SECTION, 'N/A') " +
                "ORDER BY NVL(s.SECTION, 'N/A')"
            );
            rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<String, Object>();
                row.put("section", rs.getString("SECTION_NAME"));
                row.put("students", Integer.valueOf(rs.getInt("TOTAL_STUDENTS")));
                row.put("avgMarks", Double.valueOf(rs.getDouble("AVG_MARKS")));
                row.put("attendancePct", Double.valueOf(rs.getDouble("ATTENDANCE_PCT")));
                sections.add(row);
            }
            return sections;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private Map<String, Integer> createRiskDistribution(int low, int medium, int high) {
        Map<String, Integer> distribution = new HashMap<String, Integer>();
        distribution.put("low", Integer.valueOf(low));
        distribution.put("medium", Integer.valueOf(medium));
        distribution.put("high", Integer.valueOf(high));
        return distribution;
    }

    private int intValue(Integer value) {
        return value == null ? 0 : value.intValue();
    }

    private Map<String, Map<String, Object>> createSectionAccumulator() {
        Map<String, Map<String, Object>> sections = new LinkedHashMap<String, Map<String, Object>>();
        String[] sectionKeys = { "A", "B", "C" };
        for (int i = 0; i < sectionKeys.length; i++) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("studentCount", Integer.valueOf(0));
            row.put("totalGpa", Double.valueOf(0));
            row.put("totalAttendance", Double.valueOf(0));
            row.put("highRiskCount", Integer.valueOf(0));
            sections.put(sectionKeys[i], row);
        }
        return sections;
    }

    private String sectionBucket(String rawSection) {
        if (rawSection == null) {
            return null;
        }
        String normalized = rawSection.trim().toUpperCase();
        if (normalized.endsWith("A")) {
            return "A";
        }
        if (normalized.endsWith("B")) {
            return "B";
        }
        if (normalized.endsWith("C")) {
            return "C";
        }
        return null;
    }

    private String formatSectionLabel(String rawSection) {
        String bucket = sectionBucket(rawSection);
        if (bucket != null) {
            return "Section " + bucket;
        }
        return rawSection == null || rawSection.trim().isEmpty() ? "N/A" : rawSection.trim();
    }

    private String normalizeRiskLabel(String storedRiskLevel, int calculatedRiskScore) {
        if (storedRiskLevel != null) {
            String normalized = storedRiskLevel.trim();
            if (!normalized.isEmpty()) {
                String upper = normalized.toUpperCase();
                if ("LOW".equals(upper)) {
                    return "Low";
                }
                if ("MEDIUM".equals(upper)) {
                    return "Medium";
                }
                if ("HIGH".equals(upper)) {
                    return "High";
                }
            }
        }
        return normalizeRiskLevel(calculatedRiskScore);
    }

    private String normalizeRiskLevel(double riskScore) {
        if (riskScore > 70.0) {
            return "High";
        }
        if (riskScore > 40.0) {
            return "Medium";
        }
        return "Low";
    }

    private int calculateRiskScore(double averageMarks, double attendancePct) {
        int score = (int) Math.round((100.0 - averageMarks) + (100.0 - attendancePct));
        if (score < 0) {
            return 0;
        }
        if (score > 100) {
            return 100;
        }
        return score;
    }

    private double doubleValue(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value == null) {
            return 0.0;
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0.0;
        }
    }

    private int intValue(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
