package com.student.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.student.db.DBConnection;

public class StudentDAO {

    private static final String[] SEMESTER_FOUR_COURSES = {
        "COSM",
        "COMPUTER ORIENTED STATISTICAL METHODS",
        "FCA",
        "FUNDAMENTALS OF COMPUTER ALGORITHMS",
        "DBMS",
        "DATABASE MANAGEMENT SYSTEMS",
        "PY",
        "PROGRAMMING IN PYTHON",
        "WT",
        "WEB TECHNOLOGIES",
        "ARCS",
        "ADVANCED READING COMPREHENSION SKILLS",
        "QALR-II",
        "QUANTITATIVE APTITUDE AND LOGICAL REASONING-II",
        "DBMS-LAB",
        "DBMS LAB",
        "PY-LAB",
        "PYTHON LAB",
        "WT-LAB",
        "WEB TECHNOLOGIES LAB",
        "IP-II",
        "INTEGRATED PROJECT-II",
        "TT",
        "TECHNICAL TRAINING"
    };

    public Map<String, Object> getStudentDashboard(String username) {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("name", username == null ? "Student" : username);
        data.put("section", "N/A");
        data.put("semester", "-");
        data.put("department", "-");
        data.put("attendanceRate", Double.valueOf(0));
        data.put("overallAverage", Double.valueOf(0));
        data.put("classStrength", Integer.valueOf(0));
        data.put("coordinator", "Faculty Coordinator");
        data.put("riskLabel", "Low");
        data.put("riskScore", Integer.valueOf(0));
        data.put("facultyList", new ArrayList<Map<String, Object>>());
        data.put("courseCount", Integer.valueOf(0));

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            Map<String, Object> context = loadStudentContext(con, username);
            if (context.isEmpty()) {
                return data;
            }

            String studentId = stringValue(context.get("studentId"), "");
            String section = stringValue(context.get("section"), "N/A");
            Integer semester = intObject(context.get("semester"));

            ensureStudentEnrollments(con, studentId, semester);

            List<Map<String, Object>> marks = getStudentMarks(con, studentId);
            List<Map<String, Object>> attendance = getStudentAttendance(con, studentId);
            List<Map<String, Object>> facultyCards = getStudentFacultyCards(con, studentId, semester, section);

            double overallAverage = calculateOverallAverage(marks);
            double attendanceRate = calculateAttendanceRate(attendance);
            int riskScore = calculateRiskScore(overallAverage, attendanceRate);

            data.put("name", stringValue(context.get("name"), data.get("name").toString()));
            data.put("section", section);
            data.put("semester", String.valueOf(context.get("semester")));
            data.put("department", stringValue(context.get("department"), "-"));
            data.put("overallAverage", Double.valueOf(overallAverage));
            data.put("attendanceRate", Double.valueOf(attendanceRate));
            data.put("riskScore", Integer.valueOf(riskScore));
            data.put("riskLabel", getRiskLabel(riskScore));
            data.put("facultyList", facultyCards);
            data.put("courseCount", Integer.valueOf(getTrackedCourseCount(marks, attendance, facultyCards)));
            data.put("classStrength", Integer.valueOf(getClassStrength(con, section, semester)));
            data.put("coordinator", resolveCoordinatorName(facultyCards));
        } catch (Exception e) {
            e.printStackTrace();
            data.put("error", e.getMessage());
        } finally {
            DBConnection.closeQuietly(con);
        }
        return data;
    }

    public List<Map<String, Object>> getStudentMarks(String username) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            Map<String, Object> context = loadStudentContext(con, username);
            if (context.isEmpty()) {
                return new ArrayList<Map<String, Object>>();
            }
            String studentId = stringValue(context.get("studentId"), "");
            Integer semester = intObject(context.get("semester"));
            ensureStudentEnrollments(con, studentId, semester);
            return getStudentMarks(con, studentId);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<Map<String, Object>>();
        } finally {
            DBConnection.closeQuietly(con);
        }
    }

    public List<Map<String, Object>> getStudentAttendance(String username) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            Map<String, Object> context = loadStudentContext(con, username);
            if (context.isEmpty()) {
                return new ArrayList<Map<String, Object>>();
            }
            String studentId = stringValue(context.get("studentId"), "");
            Integer semester = intObject(context.get("semester"));
            ensureStudentEnrollments(con, studentId, semester);
            return getStudentAttendance(con, studentId);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<Map<String, Object>>();
        } finally {
            DBConnection.closeQuietly(con);
        }
    }

    public Map<String, Object> getStudentAdvisory(String username) {
        Map<String, Object> advisory = new HashMap<String, Object>();
        advisory.put("riskScore", Integer.valueOf(0));
        advisory.put("riskLabel", "Low");
        advisory.put("weakSubject", "No subjects available");
        advisory.put("weakAverage", Double.valueOf(0));
        advisory.put("overallAverage", Double.valueOf(0));
        advisory.put("attendanceRate", Double.valueOf(0));
        advisory.put("recommendedHours", Double.valueOf(2.0));
        advisory.put("prioritySubjects", new ArrayList<Map<String, Object>>());
        advisory.put("recommendations", new ArrayList<String>());
        advisory.put("studyPlan", new ArrayList<Map<String, Object>>());

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            Map<String, Object> context = loadStudentContext(con, username);
            if (context.isEmpty()) {
                return advisory;
            }
            String studentId = stringValue(context.get("studentId"), "");
            Integer semester = intObject(context.get("semester"));
            ensureStudentEnrollments(con, studentId, semester);

            List<Map<String, Object>> marks = getStudentMarks(con, studentId);
            List<Map<String, Object>> attendance = getStudentAttendance(con, studentId);

            Map<String, Map<String, Object>> marksBySubject = new LinkedHashMap<String, Map<String, Object>>();
            Map<String, Map<String, Object>> attendanceBySubject = new LinkedHashMap<String, Map<String, Object>>();
            Map<String, Object> subjectIndex = new LinkedHashMap<String, Object>();

            for (Map<String, Object> row : marks) {
                String subject = stringValue(row.get("subjectName"), "Course");
                marksBySubject.put(subject, row);
                subjectIndex.put(subject, row);
            }
            for (Map<String, Object> row : attendance) {
                String subject = stringValue(row.get("subjectName"), "Course");
                attendanceBySubject.put(subject, row);
                subjectIndex.put(subject, row);
            }

            double overallAverage = calculateOverallAverage(marks);
            double attendanceRate = calculateAttendanceRate(attendance);
            int riskScore = calculateRiskScore(overallAverage, attendanceRate);

            List<Map<String, Object>> priorities = new ArrayList<Map<String, Object>>();
            for (String subject : subjectIndex.keySet()) {
                Map<String, Object> markRow = marksBySubject.get(subject);
                Map<String, Object> attendanceRow = attendanceBySubject.get(subject);
                double subjectAverage = markRow == null ? 0.0 : doubleValue(markRow.get("average"));
                double subjectAttendance = attendanceRow == null ? 0.0 : doubleValue(attendanceRow.get("percentage"));
                int subjectRisk = calculateRiskScore(subjectAverage, subjectAttendance);
                double weeklyHours = recommendedHours(subjectAverage, subjectAttendance);

                Map<String, Object> priority = new LinkedHashMap<String, Object>();
                priority.put("subjectName", subject);
                priority.put("average", Double.valueOf(subjectAverage));
                priority.put("attendance", Double.valueOf(subjectAttendance));
                priority.put("riskScore", Integer.valueOf(subjectRisk));
                priority.put("weeklyHours", Double.valueOf(weeklyHours));
                priorities.add(priority);
            }

            Collections.sort(priorities, new Comparator<Map<String, Object>>() {
                @Override
                public int compare(Map<String, Object> left, Map<String, Object> right) {
                    return Integer.valueOf(intValue(right.get("riskScore"))).compareTo(Integer.valueOf(intValue(left.get("riskScore"))));
                }
            });

            String weakSubject = priorities.isEmpty() ? "No subjects available" : stringValue(priorities.get(0).get("subjectName"), "No subjects available");
            double weakAverage = priorities.isEmpty() ? 0.0 : doubleValue(priorities.get(0).get("average"));
            double recommendedHours = priorities.isEmpty() ? 2.0 : doubleValue(priorities.get(0).get("weeklyHours"));

            advisory.put("riskScore", Integer.valueOf(riskScore));
            advisory.put("riskLabel", getRiskLabel(riskScore));
            advisory.put("weakSubject", weakSubject);
            advisory.put("weakAverage", Double.valueOf(weakAverage));
            advisory.put("overallAverage", Double.valueOf(overallAverage));
            advisory.put("attendanceRate", Double.valueOf(attendanceRate));
            advisory.put("recommendedHours", Double.valueOf(recommendedHours));
            advisory.put("prioritySubjects", priorities);
            advisory.put("recommendations", buildRecommendations(overallAverage, attendanceRate, priorities));
            advisory.put("studyPlan", buildStudyPlan(priorities));
        } catch (Exception e) {
            e.printStackTrace();
            advisory.put("error", e.getMessage());
        } finally {
            DBConnection.closeQuietly(con);
        }
        return advisory;
    }

    public static String calculateGrade(double average) {
        if (average >= 80) {
            return "A";
        }
        if (average >= 70) {
            return "B";
        }
        if (average >= 60) {
            return "C";
        }
        return "Fail";
    }

    private Map<String, Object> loadStudentContext(Connection con, String username) throws Exception {
        Map<String, Object> context = new HashMap<String, Object>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT s.STUDENT_ID, NVL(s.NAME, u.USERNAME) AS STUDENT_NAME, " +
                "NVL(s.SECTION, 'N/A') AS SECTION, NVL(s.SEMESTER, 0) AS SEMESTER, " +
                "NVL(s.DEPARTMENT, 'General') AS DEPARTMENT, NVL(s.YEAR, 0) AS YEAR_VALUE " +
                "FROM USERS u JOIN STUDENTS s ON s.USER_ID = u.USER_ID " +
                "WHERE UPPER(u.USERNAME) = UPPER(?) " +
                "UNION ALL " +
                "SELECT s.STUDENT_ID, NVL(s.NAME, ?) AS STUDENT_NAME, " +
                "NVL(s.SECTION, 'N/A') AS SECTION, NVL(s.SEMESTER, 0) AS SEMESTER, " +
                "NVL(s.DEPARTMENT, 'General') AS DEPARTMENT, NVL(s.YEAR, 0) AS YEAR_VALUE " +
                "FROM STUDENTS s WHERE UPPER(s.STUDENT_ID) = UPPER(?)"
            );
            ps.setString(1, username);
            ps.setString(2, username);
            ps.setString(3, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                context.put("studentId", rs.getString("STUDENT_ID"));
                context.put("name", rs.getString("STUDENT_NAME"));
                context.put("section", rs.getString("SECTION"));
                context.put("semester", Integer.valueOf(rs.getInt("SEMESTER")));
                context.put("department", rs.getString("DEPARTMENT"));
                context.put("year", Integer.valueOf(rs.getInt("YEAR_VALUE")));
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
        return context;
    }

    private List<Map<String, Object>> getStudentMarks(Connection con, String studentId) throws Exception {
        List<Map<String, Object>> marks = new ArrayList<Map<String, Object>>();
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            String sql =
                "SELECT c.COURSE_ID, c.COURSE_NAME, NVL(m.INTERNAL, 0) AS TEST1_SCORE, " +
                "NVL(m.EXTERNAL, 0) AS TEST2_SCORE, NVL(m.TOTAL, 0) AS FINAL_SCORE, " +
                "ROUND((NVL(m.INTERNAL, 0) + NVL(m.EXTERNAL, 0) + NVL(m.TOTAL, 0)) / 3, 1) AS AVERAGE_SCORE, " +
                "NVL(m.GRADE, ?) AS GRADE " +
                "FROM (" + getTrackedCourseSql() + ") tracked " +
                "JOIN COURSES c ON c.COURSE_ID = tracked.COURSE_ID " +
                "LEFT JOIN MARKS m ON m.STUDENT_ID = ? AND m.COURSE_ID = c.COURSE_ID " +
                "ORDER BY c.COURSE_NAME";
            ps = con.prepareStatement(sql);
            ps.setString(1, calculateGrade(0));
            ps.setString(2, studentId);
            ps.setString(3, studentId);
            ps.setString(4, studentId);
            ps.setString(5, studentId);
            rs = ps.executeQuery();

            while (rs.next()) {
                double test1 = rs.getDouble("TEST1_SCORE");
                double test2 = rs.getDouble("TEST2_SCORE");
                double finalExam = rs.getDouble("FINAL_SCORE");
                double average = rs.getDouble("AVERAGE_SCORE");

                Map<String, Object> row = new HashMap<String, Object>();
                row.put("courseId", Long.valueOf(rs.getLong("COURSE_ID")));
                row.put("subjectName", rs.getString("COURSE_NAME"));
                row.put("test1", Double.valueOf(test1));
                row.put("test2", Double.valueOf(test2));
                row.put("finalExam", Double.valueOf(finalExam));
                row.put("average", Double.valueOf(average));
                row.put("grade", rs.getString("GRADE"));
                marks.add(row);
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
        return marks;
    }

    private List<Map<String, Object>> getStudentAttendance(Connection con, String studentId) throws Exception {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            String sql =
                "SELECT c.COURSE_ID, c.COURSE_NAME, NVL(a.ATTENDED, 0) AS ATTENDED_CLASSES, " +
                "NVL(a.TOTAL_CLASSES, 0) AS TOTAL_CLASSES, " +
                "NVL(a.PERCENTAGE, CASE WHEN NVL(a.TOTAL_CLASSES, 0) = 0 THEN 0 ELSE ROUND((NVL(a.ATTENDED, 0) * 100.0) / a.TOTAL_CLASSES, 1) END) AS ATTENDANCE_PERCENTAGE " +
                "FROM (" + getTrackedCourseSql() + ") tracked " +
                "JOIN COURSES c ON c.COURSE_ID = tracked.COURSE_ID " +
                "LEFT JOIN ATTENDANCE a ON a.STUDENT_ID = ? AND a.COURSE_ID = c.COURSE_ID " +
                "ORDER BY c.COURSE_NAME";
            ps = con.prepareStatement(sql);
            ps.setString(1, studentId);
            ps.setString(2, studentId);
            ps.setString(3, studentId);
            ps.setString(4, studentId);
            rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<String, Object>();
                row.put("courseId", Long.valueOf(rs.getLong("COURSE_ID")));
                row.put("subjectName", rs.getString("COURSE_NAME"));
                row.put("present", Integer.valueOf(rs.getInt("ATTENDED_CLASSES")));
                row.put("total", Integer.valueOf(rs.getInt("TOTAL_CLASSES")));
                row.put("percentage", Double.valueOf(rs.getDouble("ATTENDANCE_PERCENTAGE")));
                rows.add(row);
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
        return rows;
    }

    private List<Map<String, Object>> getStudentFacultyCards(Connection con, String studentId, Integer semester, String section) throws Exception {
        List<Map<String, Object>> cards = new ArrayList<Map<String, Object>>();
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            String sql =
                "SELECT DISTINCT NVL(f.NAME, 'Faculty Not Assigned') AS FACULTY_NAME, c.COURSE_NAME, " +
                "NVL(f.EMAIL, 'Email not available') AS FACULTY_EMAIL, c.DEPARTMENT " +
                "FROM COURSES c " +
                "JOIN FACULTY_COURSES fc ON fc.COURSE_ID = c.COURSE_ID " +
                "JOIN FACULTY f ON f.FACULTY_ID = fc.FACULTY_ID " +
                "ORDER BY c.COURSE_NAME, FACULTY_NAME";
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            Map<String, Boolean> seen = new LinkedHashMap<String, Boolean>();
            while (rs.next()) {
                String courseName = rs.getString("COURSE_NAME");
                String department = rs.getString("DEPARTMENT");
                if (!isCourseMappedToSemester(courseName, department, semester)) {
                    continue;
                }

                String key = rs.getString("FACULTY_NAME") + "|" + courseName;
                if (seen.containsKey(key)) {
                    continue;
                }
                seen.put(key, Boolean.TRUE);

                Map<String, Object> card = new HashMap<String, Object>();
                card.put("facultyName", rs.getString("FACULTY_NAME"));
                card.put("courseName", courseName);
                card.put("facultyEmail", rs.getString("FACULTY_EMAIL"));
                card.put("officeHours", buildOfficeHours(rs.getString("FACULTY_NAME"), section, semester));
                cards.add(card);
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
        return cards;
    }

    private int getClassStrength(Connection con, String section, Integer semester) throws Exception {
        if (section == null || semester == null) {
            return 0;
        }
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM STUDENTS " +
                "WHERE (UPPER(NVL(SECTION, 'N/A')) = UPPER(?) OR UPPER(NVL(SECTION, 'N/A')) = UPPER(?)) " +
                "AND NVL(SEMESTER, 0) = ?"
            );
            ps.setString(1, section);
            ps.setString(2, toQualifiedSection(section, semester));
            ps.setInt(3, semester.intValue());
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

    private String resolveStudentId(Connection con, String username) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT s.STUDENT_ID FROM USERS u JOIN STUDENTS s ON s.USER_ID = u.USER_ID WHERE UPPER(u.USERNAME) = UPPER(?)"
            );
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString(1);
            }
            return null;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private void ensureStudentEnrollments(Connection con, String studentId, Integer semester) throws Exception {
        if (studentId == null || studentId.trim().isEmpty() || semester == null) {
            return;
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COURSE_ID, COURSE_NAME, NVL(DEPARTMENT, '') AS DEPARTMENT FROM COURSES ORDER BY COURSE_ID");
            rs = ps.executeQuery();
            while (rs.next()) {
                long courseId = rs.getLong("COURSE_ID");
                String courseName = rs.getString("COURSE_NAME");
                String department = rs.getString("DEPARTMENT");
                if (isCourseMappedToSemester(courseName, department, semester)) {
                    ensureEnrollment(con, studentId, courseId);
                }
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private void ensureEnrollment(Connection con, String studentId, long courseId) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COUNT(*) FROM ENROLLMENTS WHERE STUDENT_ID = ? AND COURSE_ID = ?");
            ps.setString(1, studentId);
            ps.setLong(2, courseId);
            rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);

            ps = con.prepareStatement("INSERT INTO ENROLLMENTS (ENROLL_ID, STUDENT_ID, COURSE_ID) VALUES (?, ?, ?)");
            ps.setLong(1, nextEnrollmentId(con));
            ps.setString(2, studentId);
            ps.setLong(3, courseId);
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private boolean hasTrackedCourseLinks(Connection con, String studentId) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM (" +
                "SELECT COURSE_ID FROM MARKS WHERE STUDENT_ID = ? " +
                "UNION SELECT COURSE_ID FROM ATTENDANCE WHERE STUDENT_ID = ? " +
                "UNION SELECT COURSE_ID FROM ENROLLMENTS WHERE STUDENT_ID = ?" +
                ")"
            );
            ps.setString(1, studentId);
            ps.setString(2, studentId);
            ps.setString(3, studentId);
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private long nextEnrollmentId(Connection con) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT NVL(MAX(ENROLL_ID), 0) + 1 FROM ENROLLMENTS");
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 1L;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private boolean isCourseMappedToSemester(String courseName, String department, Integer semester) {
        Integer inferredSemester = inferSemester(courseName, department);
        return inferredSemester != null && semester != null && inferredSemester.intValue() == semester.intValue();
    }

    private Integer inferSemester(String courseName, String department) {
        String normalizedDepartment = department == null ? "" : department.trim().toUpperCase();
        for (int semester = 1; semester <= 8; semester++) {
            if (normalizedDepartment.contains("SEMESTER " + semester) || normalizedDepartment.contains("SEM " + semester)) {
                return Integer.valueOf(semester);
            }
        }

        String normalizedCourseName = courseName == null ? "" : courseName.trim().toUpperCase();
        for (int i = 0; i < SEMESTER_FOUR_COURSES.length; i++) {
            if (SEMESTER_FOUR_COURSES[i].equals(normalizedCourseName)) {
                return Integer.valueOf(4);
            }
        }
        return null;
    }

    private String getTrackedCourseSql() {
        return
            "SELECT DISTINCT COURSE_ID FROM ENROLLMENTS WHERE STUDENT_ID = ? " +
            "UNION " +
            "SELECT DISTINCT COURSE_ID FROM MARKS WHERE STUDENT_ID = ? " +
            "UNION " +
            "SELECT DISTINCT COURSE_ID FROM ATTENDANCE WHERE STUDENT_ID = ?";
    }

    private int getTrackedCourseCount(List<Map<String, Object>> marks, List<Map<String, Object>> attendance, List<Map<String, Object>> facultyCards) {
        Map<String, Boolean> subjects = new LinkedHashMap<String, Boolean>();
        for (int i = 0; i < marks.size(); i++) {
            subjects.put(stringValue(marks.get(i).get("subjectName"), "Course"), Boolean.TRUE);
        }
        for (int i = 0; i < attendance.size(); i++) {
            subjects.put(stringValue(attendance.get(i).get("subjectName"), "Course"), Boolean.TRUE);
        }
        for (int i = 0; i < facultyCards.size(); i++) {
            subjects.put(stringValue(facultyCards.get(i).get("courseName"), "Course"), Boolean.TRUE);
        }
        return subjects.size();
    }

    private double calculateOverallAverage(List<Map<String, Object>> marks) {
        if (marks == null || marks.isEmpty()) {
            return 0;
        }
        double total = 0;
        for (int i = 0; i < marks.size(); i++) {
            total += doubleValue(marks.get(i).get("average"));
        }
        return roundOneDecimal(total / marks.size());
    }

    private double calculateAttendanceRate(List<Map<String, Object>> attendance) {
        if (attendance == null || attendance.isEmpty()) {
            return 0;
        }
        int attended = 0;
        int totalClasses = 0;
        for (int i = 0; i < attendance.size(); i++) {
            Map<String, Object> row = attendance.get(i);
            attended += intValue(row.get("present"));
            totalClasses += intValue(row.get("total"));
        }
        if (totalClasses == 0) {
            return 0;
        }
        return roundOneDecimal((attended * 100.0) / totalClasses);
    }

    private int calculateRiskScore(double overallAverage, double attendanceRate) {
        double raw = (100 - overallAverage) + (100 - attendanceRate);
        int score = (int) Math.round(raw);
        if (score < 0) {
            return 0;
        }
        if (score > 100) {
            return 100;
        }
        return score;
    }

    private String getRiskLabel(int riskScore) {
        if (riskScore > 70) {
            return "High";
        }
        if (riskScore > 40) {
            return "Medium";
        }
        return "Low";
    }

    private List<String> buildRecommendations(double overallAverage, double attendanceRate, List<Map<String, Object>> priorities) {
        List<String> recommendations = new ArrayList<String>();
        if (overallAverage < 60) {
            recommendations.add("Prioritize foundational revision to lift your average above 60%.");
        } else if (overallAverage < 75) {
            recommendations.add("Push two focused study sessions this week to move your average toward distinction.");
        }
        if (attendanceRate < 75) {
            recommendations.add("Attend every upcoming class until your attendance rises above 75%.");
        }
        if (!priorities.isEmpty()) {
            Map<String, Object> first = priorities.get(0);
            recommendations.add(
                "Spend " + doubleValue(first.get("weeklyHours")) + " hours this week on " +
                stringValue(first.get("subjectName"), "your weakest subject") + "."
            );
        }
        if (recommendations.isEmpty()) {
            recommendations.add("Maintain your current pace and keep weekly revision sessions consistent.");
        }
        return recommendations;
    }

    private List<Map<String, Object>> buildStudyPlan(List<Map<String, Object>> priorities) {
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        List<Map<String, Object>> plan = new ArrayList<Map<String, Object>>();
        if (priorities.isEmpty()) {
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("day", "Sunday");
            row.put("subjectName", "Recovery / light revision day");
            row.put("hours", Double.valueOf(0.5));
            plan.add(row);
            return plan;
        }

        int dayIndex = 0;
        for (int i = 0; i < priorities.size() && i < days.length; i++) {
            Map<String, Object> priority = priorities.get(i);
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("day", days[dayIndex % days.length]);
            row.put("subjectName", stringValue(priority.get("subjectName"), "Course"));
            row.put("hours", Double.valueOf(doubleValue(priority.get("weeklyHours"))));
            plan.add(row);
            dayIndex++;
        }
        return plan;
    }

    private String resolveCoordinatorName(List<Map<String, Object>> facultyCards) {
        if (facultyCards == null || facultyCards.isEmpty()) {
            return "Dr.M.purnachary";
        }
        for (int i = 0; i < facultyCards.size(); i++) {
            String facultyName = stringValue(facultyCards.get(i).get("facultyName"), "");
            if (facultyName.toLowerCase().contains("purnachary")) {
                return facultyName;
            }
        }
        return stringValue(facultyCards.get(0).get("facultyName"), "Faculty Coordinator");
    }

    private String buildOfficeHours(String facultyName, String section, Integer semester) {
        String safeSection = stringValue(section, "CSE-A");
        int safeSemester = semester == null ? 4 : semester.intValue();
        String lowerName = facultyName == null ? "" : facultyName.toLowerCase();
        if (lowerName.contains("purnachary")) {
            return "Mon, Wed 10:00 AM - 12:00 PM";
        }
        if (lowerName.contains("deepika")) {
            return "Tue, Thu 2:00 PM - 4:00 PM";
        }
        if (lowerName.contains("madar")) {
            return "Mon, Fri 1:00 PM - 3:00 PM";
        }
        return "Section " + safeSection + " - Semester " + safeSemester;
    }

    private String toQualifiedSection(String section, Integer semester) {
        String normalized = normalizeSection(section);
        if (normalized == null || normalized.isEmpty() || semester == null) {
            return normalized;
        }
        if (normalized.matches("^[A-Z]+-\\d+[A-Z]$")) {
            return normalized;
        }
        if (normalized.matches("^[A-Z]+-[A-Z]$")) {
            return normalized.substring(0, normalized.length() - 1) + semester.intValue() + normalized.substring(normalized.length() - 1);
        }
        return normalized;
    }

    private String normalizeSection(String section) {
        return section == null ? null : section.trim().toUpperCase();
    }

    private double recommendedHours(double average, double attendanceRate) {
        double hours = 1.5 + ((100 - average) / 25.0);
        if (attendanceRate < 75) {
            hours += 0.5;
        }
        if (hours > 4.0) {
            return 4.0;
        }
        if (hours < 1.5) {
            return 1.5;
        }
        return roundOneDecimal(hours);
    }

    private String stringValue(Object value, String fallback) {
        return value == null ? fallback : value.toString();
    }

    private int intValue(Object value) {
        if (value instanceof Integer) {
            return ((Integer) value).intValue();
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }

    private Integer intObject(Object value) {
        return Integer.valueOf(intValue(value));
    }

    private long longValue(Object value) {
        if (value instanceof Long) {
            return ((Long) value).longValue();
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception e) {
            return 0L;
        }
    }

    private double doubleValue(Object value) {
        if (value instanceof Double) {
            return ((Double) value).doubleValue();
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
