package com.student.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.student.db.DBConnection;
import com.student.model.FacultyAnalytics;

public class FacultyDAO {

    private static final String[] SECTION_OPTIONS = { "CSE-A", "CSE-B", "CSE-C" };
    private static final Object[][] DEFAULT_SUBJECT_CATALOG = {
        { Integer.valueOf(1), "COSM", "Computer Oriented Statistical Methods", Integer.valueOf(4) },
        { Integer.valueOf(2), "FCA", "Fundamentals of Computer Algorithms", Integer.valueOf(4) },
        { Integer.valueOf(3), "DBMS", "Database Management Systems", Integer.valueOf(4) },
        { Integer.valueOf(4), "PY", "Programming in Python", Integer.valueOf(4) },
        { Integer.valueOf(5), "WT", "Web Technologies", Integer.valueOf(4) },
        { Integer.valueOf(6), "ARCS", "Advanced Reading Comprehension Skills", Integer.valueOf(4) },
        { Integer.valueOf(7), "QALR-II", "Quantitative Aptitude and Logical Reasoning-II", Integer.valueOf(4) },
        { Integer.valueOf(8), "DBMS-LAB", "DBMS Lab", Integer.valueOf(4) },
        { Integer.valueOf(9), "PY-LAB", "Python Lab", Integer.valueOf(4) },
        { Integer.valueOf(10), "WT-LAB", "Web Technologies Lab", Integer.valueOf(4) },
        { Integer.valueOf(11), "IP-II", "Integrated Project-II", Integer.valueOf(4) },
        { Integer.valueOf(12), "TT", "Technical Training", Integer.valueOf(4) }
    };

    public List<FacultyAnalytics> getFacultyAnalytics() {
        return getFacultyAnalytics(null, null, true);
    }

    public List<FacultyAnalytics> getFacultyAnalytics(String sectionFilter, String searchQuery, boolean sortGpaHighToLow) {
        List<FacultyAnalytics> facultyList = new ArrayList<FacultyAnalytics>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            String orderBy = sortGpaHighToLow
                ? " ORDER BY AVG_CLASS_GPA DESC, FACULTY_NAME ASC, SUBJECT_NAME ASC "
                : " ORDER BY AVG_CLASS_GPA ASC, FACULTY_NAME ASC, SUBJECT_NAME ASC ";

            String sql =
                "SELECT NVL(f.NAME, u.USERNAME) AS FACULTY_NAME, " +
                "c.COURSE_NAME AS SUBJECT_NAME, " +
                "NVL(sec.SECTIONS_HANDLED, 'Not assigned yet') AS SECTIONS_HANDLED, " +
                "NVL(ROUND(AVG((NVL(m.INTERNAL, 0) + NVL(m.EXTERNAL, 0) + NVL(m.TOTAL, 0)) / 3) / 10, 1), 0) AS AVG_CLASS_GPA, " +
                "NVL(ROUND(AVG(NVL(a.PERCENTAGE, 0)), 0), 0) AS AVG_ATTENDANCE, " +
                "NVL(ROUND(CASE WHEN COUNT(DISTINCT e.STUDENT_ID) = 0 THEN 0 " +
                "ELSE (SUM(CASE WHEN UPPER(NVL(ss.RISK_LEVEL, 'LOW')) = 'HIGH' THEN 1 ELSE 0 END) * 100.0 / COUNT(DISTINCT e.STUDENT_ID)) END, 0), 0) AS HIGH_RISK_PCT, " +
                "CASE " +
                "WHEN COUNT(DISTINCT e.STUDENT_ID) = 0 THEN 'Pending' " +
                "WHEN COUNT(m.MARK_ID) > 0 OR COUNT(a.ATTENDANCE_ID) > 0 THEN 'On Time' " +
                "ELSE 'Delayed' END AS SUBMISSION_STATUS " +
                "FROM FACULTY f " +
                "JOIN USERS u ON u.USER_ID = f.USER_ID " +
                "JOIN FACULTY_COURSES fc ON fc.FACULTY_ID = f.FACULTY_ID " +
                "JOIN COURSES c ON c.COURSE_ID = fc.COURSE_ID " +
                "LEFT JOIN ENROLLMENTS e ON e.COURSE_ID = fc.COURSE_ID " +
                "LEFT JOIN STUDENTS s ON s.STUDENT_ID = e.STUDENT_ID " +
                "LEFT JOIN MARKS m ON m.STUDENT_ID = e.STUDENT_ID AND m.COURSE_ID = fc.COURSE_ID " +
                "LEFT JOIN ATTENDANCE a ON a.STUDENT_ID = e.STUDENT_ID AND a.COURSE_ID = fc.COURSE_ID " +
                "LEFT JOIN STUDENT_SUMMARY ss ON ss.STUDENT_ID = e.STUDENT_ID " +
                "LEFT JOIN (" +
                    "SELECT x.COURSE_ID, LISTAGG(x.SECTION_NAME, ', ') WITHIN GROUP (ORDER BY x.SECTION_NAME) AS SECTIONS_HANDLED " +
                    "FROM (" +
                        "SELECT DISTINCT en.COURSE_ID, NVL(st.SECTION, 'N/A') AS SECTION_NAME " +
                        "FROM ENROLLMENTS en " +
                        "JOIN STUDENTS st ON st.STUDENT_ID = en.STUDENT_ID" +
                    ") x GROUP BY x.COURSE_ID" +
                ") sec ON sec.COURSE_ID = fc.COURSE_ID " +
                "WHERE (? IS NULL OR ? = '' OR UPPER(NVL(f.NAME, u.USERNAME)) LIKE '%' || UPPER(?) || '%') " +
                "AND (? IS NULL OR ? = '' OR UPPER(NVL(sec.SECTIONS_HANDLED, 'Not assigned yet')) LIKE '%' || UPPER(?) || '%') " +
                "GROUP BY NVL(f.NAME, u.USERNAME), c.COURSE_NAME, NVL(sec.SECTIONS_HANDLED, 'Not assigned yet')" +
                orderBy;

            ps = con.prepareStatement(sql);
            ps.setString(1, searchQuery);
            ps.setString(2, searchQuery);
            ps.setString(3, searchQuery);
            ps.setString(4, sectionFilter);
            ps.setString(5, sectionFilter);
            ps.setString(6, sectionFilter);
            rs = ps.executeQuery();

            while (rs.next()) {
                FacultyAnalytics row = new FacultyAnalytics();
                row.setFacultyName(rs.getString("FACULTY_NAME"));
                row.setSubject(rs.getString("SUBJECT_NAME"));
                row.setSection(rs.getString("SECTIONS_HANDLED"));
                row.setSectionsHandled(rs.getString("SECTIONS_HANDLED"));
                row.setAvgClassGpa(roundOneDecimal(rs.getDouble("AVG_CLASS_GPA")));
                row.setAvgAttendance(roundOneDecimal(rs.getDouble("AVG_ATTENDANCE")));
                row.setHighRiskPercent(roundOneDecimal(rs.getDouble("HIGH_RISK_PCT")));
                row.setSubmissionStatus(rs.getString("SUBMISSION_STATUS"));
                facultyList.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }
        return facultyList;
    }

    private List<Integer> buildSemesterList() {
        List<Integer> semesters = new ArrayList<Integer>();
        for (int semester = 1; semester <= 8; semester++) {
            semesters.add(Integer.valueOf(semester));
        }
        return semesters;
    }

    private List<String> buildSectionList() {
        List<String> sections = new ArrayList<String>();
        for (int i = 0; i < SECTION_OPTIONS.length; i++) {
            sections.add(SECTION_OPTIONS[i]);
        }
        return sections;
    }

    private String normalizeSectionForDatabase(String section, Integer semester) {
        if (section == null || section.trim().isEmpty()) {
            return null;
        }

        return section.trim().toUpperCase();
    }

    private String buildQualifiedSectionName(String section, Integer semester) {
        String normalizedSection = normalizeSectionForDatabase(section, semester);
        if (normalizedSection == null || normalizedSection.isEmpty()) {
            return null;
        }

        if (normalizedSection.matches("CSE-\\d+[A-Z]")) {
            return normalizedSection;
        }

        if (semester == null || semester.intValue() <= 0) {
            return normalizedSection;
        }

        if (normalizedSection.matches("CSE-[A-Z]")) {
            return "CSE-" + semester.intValue() + normalizedSection.substring(normalizedSection.length() - 1);
        }

        return normalizedSection;
    }

    private String buildCourseDisplayName(String courseName) {
        if (courseName == null) {
            return "";
        }
        String trimmed = courseName.trim();
        for (int i = 0; i < DEFAULT_SUBJECT_CATALOG.length; i++) {
            String subjectCode = String.valueOf(DEFAULT_SUBJECT_CATALOG[i][1]);
            String subjectTitle = String.valueOf(DEFAULT_SUBJECT_CATALOG[i][2]);
            if (subjectCode.equalsIgnoreCase(trimmed) || subjectTitle.equalsIgnoreCase(trimmed)) {
                return subjectTitle;
            }
        }
        return trimmed;
    }

    private void ensureDefaultCourses(Connection con) throws Exception {
        for (int i = 0; i < DEFAULT_SUBJECT_CATALOG.length; i++) {
            Integer courseId = (Integer) DEFAULT_SUBJECT_CATALOG[i][0];
            String courseCode = String.valueOf(DEFAULT_SUBJECT_CATALOG[i][1]);
            Integer credits = (Integer) DEFAULT_SUBJECT_CATALOG[i][3];

            PreparedStatement checkPs = null;
            ResultSet checkRs = null;
            try {
                checkPs = con.prepareStatement("SELECT COUNT(*) FROM COURSES WHERE COURSE_ID = ? OR UPPER(COURSE_NAME) = UPPER(?)");
                checkPs.setInt(1, courseId.intValue());
                checkPs.setString(2, courseCode);
                checkRs = checkPs.executeQuery();
                if (checkRs.next() && checkRs.getInt(1) > 0) {
                    continue;
                }
            } finally {
                DBConnection.closeQuietly(checkRs);
                DBConnection.closeQuietly(checkPs);
            }

            PreparedStatement insertPs = null;
            try {
                insertPs = con.prepareStatement(
                    "INSERT INTO COURSES (COURSE_ID, COURSE_NAME, DEPARTMENT, CREDITS) VALUES (?, ?, ?, ?)"
                );
                insertPs.setInt(1, courseId.intValue());
                insertPs.setString(2, courseCode);
                insertPs.setString(3, "Semester 4");
                insertPs.setInt(4, credits.intValue());
                insertPs.executeUpdate();
            } finally {
                DBConnection.closeQuietly(insertPs);
            }
        }
    }

    public List<String> getFacultyAnalyticsSections() {
        List<String> sections = new ArrayList<String>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement(
                "SELECT DISTINCT NVL(SECTION, 'N/A') AS SECTION_NAME FROM STUDENTS ORDER BY SECTION_NAME"
            );
            rs = ps.executeQuery();
            while (rs.next()) {
                String sectionName = rs.getString("SECTION_NAME");
                if (sectionName != null && !sectionName.trim().isEmpty()) {
                    sections.add(sectionName);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }
        return sections;
    }

    public Map<String, Object> getFacultyDashboard(String username, Integer semester, String section) {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("facultyName", "Faculty");
        data.put("assignedCourses", new ArrayList<Map<String, Object>>());
        data.put("semesters", new ArrayList<Integer>());
        data.put("sections", new ArrayList<String>());
        data.put("selectedSemester", semester == null ? "" : String.valueOf(semester));
        data.put("selectedSection", section == null ? "" : section);
        data.put("totalStudents", Integer.valueOf(0));
        data.put("classAverage", Double.valueOf(0));
        data.put("attendancePct", Double.valueOf(0));
        data.put("failCount", Integer.valueOf(0));
        data.put("riskLevel", "Low");
        data.put("marksImprovement", Double.valueOf(0));
        data.put("attendanceChange", Double.valueOf(0));
        data.put("gpaDifference", Double.valueOf(0));

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            Long facultyId = resolveFacultyId(con, username);
            if (facultyId == null) {
                return data;
            }

            data.put("facultyName", resolveFacultyName(con, username));
            List<Map<String, Object>> courses = getAssignedCourses(con, facultyId.longValue());
            data.put("assignedCourses", courses);
            data.put("semesters", getFacultySemesters(con, facultyId.longValue(), null));
            data.put("sections", getFacultySections(con, facultyId.longValue(), null, semester));

            Map<String, Object> stats = getFacultyStats(con, facultyId.longValue(), semester, section);
            data.putAll(stats);
        } catch (Exception e) {
            e.printStackTrace();
            data.put("error", e.getMessage());
        } finally {
            DBConnection.closeQuietly(con);
        }
        return data;
    }

    public List<Map<String, Object>> getAssignedCourses(String username) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            Long facultyId = resolveFacultyId(con, username);
            if (facultyId == null) {
                return new ArrayList<Map<String, Object>>();
            }
            return getAssignedCourses(con, facultyId.longValue());
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<Map<String, Object>>();
        } finally {
            DBConnection.closeQuietly(con);
        }
    }

    public List<Integer> getFacultySemesters(String username, Long courseId) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            Long facultyId = resolveFacultyId(con, username);
            if (facultyId == null) {
                return new ArrayList<Integer>();
            }
            return getFacultySemesters(con, facultyId.longValue(), courseId);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<Integer>();
        } finally {
            DBConnection.closeQuietly(con);
        }
    }

    public List<String> getFacultySections(String username, Long courseId, Integer semester) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            Long facultyId = resolveFacultyId(con, username);
            if (facultyId == null) {
                return new ArrayList<String>();
            }
            return getFacultySections(con, facultyId.longValue(), courseId, semester);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<String>();
        } finally {
            DBConnection.closeQuietly(con);
        }
    }

    public List<Map<String, Object>> getStudentsForMarksEntry(String username, Long courseId, Integer semester, String section) {
        return getFacultyStudents(username, courseId, semester, section);
    }

    public List<Map<String, Object>> getStudentsForAttendanceEntry(String username, Long courseId, Integer semester, String section) {
        return getFacultyStudents(username, courseId, semester, section);
    }

    public boolean saveMarks(String username, long courseId, Integer semester, String section,
                             String[] studentIds, String[] test1Values, String[] test2Values, String[] finalExamValues) {
        Connection con = null;
        PreparedStatement ps = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            Long facultyId = resolveFacultyId(con, username);
            if (facultyId == null || !hasFacultyCourse(con, facultyId.longValue(), courseId)) {
                return false;
            }

            if (studentIds != null) {
                for (int i = 0; i < studentIds.length; i++) {
                    String studentId = studentIds[i] == null ? "" : studentIds[i].trim().toUpperCase();
                    if (studentId.isEmpty() || !isStudentAllowed(con, facultyId.longValue(), courseId, studentId, semester, section)) {
                        continue;
                    }

                    ensureEnrollment(con, studentId, courseId);

                    double test1 = parseDouble(test1Values, i);
                    double test2 = parseDouble(test2Values, i);
                    double finalExam = parseDouble(finalExamValues, i);
                    double average = roundOneDecimal((test1 + test2 + finalExam) / 3.0);
                    String grade = StudentDAO.calculateGrade(average);

                    ps = con.prepareStatement(
                        "UPDATE MARKS SET INTERNAL = ?, EXTERNAL = ?, TOTAL = ?, GRADE = ? WHERE STUDENT_ID = ? AND COURSE_ID = ?"
                    );
                    ps.setDouble(1, test1);
                    ps.setDouble(2, test2);
                    ps.setDouble(3, finalExam);
                    ps.setString(4, grade);
                    ps.setString(5, studentId);
                    ps.setLong(6, courseId);
                    int updated = ps.executeUpdate();
                    DBConnection.closeQuietly(ps);

                    if (updated == 0) {
                        ps = con.prepareStatement(
                            "INSERT INTO MARKS (MARK_ID, STUDENT_ID, COURSE_ID, INTERNAL, EXTERNAL, TOTAL, GRADE) VALUES (?, ?, ?, ?, ?, ?, ?)"
                        );
                        ps.setLong(1, getNextId(con, "MARKS", "MARK_ID"));
                        ps.setString(2, studentId);
                        ps.setLong(3, courseId);
                        ps.setDouble(4, test1);
                        ps.setDouble(5, test2);
                        ps.setDouble(6, finalExam);
                        ps.setString(7, grade);
                        ps.executeUpdate();
                        DBConnection.closeQuietly(ps);
                    }

                    refreshStudentSummary(con, studentId);
                }
            }

            con.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            rollbackQuietly(con);
            return false;
        } finally {
            DBConnection.closeQuietly(ps);
            resetAutoCommit(con);
            DBConnection.closeQuietly(con);
        }
    }

    public boolean saveAttendance(String username, long courseId, Integer semester, String section,
                                  String[] studentIds, String[] statuses) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            Long facultyId = resolveFacultyId(con, username);
            if (facultyId == null || !hasFacultyCourse(con, facultyId.longValue(), courseId)) {
                return false;
            }

            if (studentIds != null) {
                for (int i = 0; i < studentIds.length; i++) {
                    String studentId = studentIds[i] == null ? "" : studentIds[i].trim().toUpperCase();
                    if (studentId.isEmpty() || !isStudentAllowed(con, facultyId.longValue(), courseId, studentId, semester, section)) {
                        continue;
                    }

                    ensureEnrollment(con, studentId, courseId);

                    String status = statuses != null && i < statuses.length ? statuses[i] : "A";
                    boolean present = "P".equalsIgnoreCase(status);

                    ps = con.prepareStatement(
                        "SELECT ATTENDANCE_ID, NVL(TOTAL_CLASSES, 0), NVL(ATTENDED, 0) FROM ATTENDANCE WHERE STUDENT_ID = ? AND COURSE_ID = ?"
                    );
                    ps.setString(1, studentId);
                    ps.setLong(2, courseId);
                    rs = ps.executeQuery();

                    if (rs.next()) {
                        long attendanceId = rs.getLong("ATTENDANCE_ID");
                        int totalClasses = rs.getInt(2) + 1;
                        int attended = rs.getInt(3) + (present ? 1 : 0);
                        DBConnection.closeQuietly(rs);
                        DBConnection.closeQuietly(ps);

                        ps = con.prepareStatement(
                            "UPDATE ATTENDANCE SET TOTAL_CLASSES = ?, ATTENDED = ?, PERCENTAGE = ? WHERE ATTENDANCE_ID = ?"
                        );
                        ps.setInt(1, totalClasses);
                        ps.setInt(2, attended);
                        ps.setDouble(3, buildPercentage(attended, totalClasses));
                        ps.setLong(4, attendanceId);
                        ps.executeUpdate();
                        DBConnection.closeQuietly(ps);
                    } else {
                        DBConnection.closeQuietly(rs);
                        DBConnection.closeQuietly(ps);

                        int totalClasses = 1;
                        int attended = present ? 1 : 0;
                        ps = con.prepareStatement(
                            "INSERT INTO ATTENDANCE (ATTENDANCE_ID, STUDENT_ID, COURSE_ID, TOTAL_CLASSES, ATTENDED, PERCENTAGE) VALUES (?, ?, ?, ?, ?, ?)"
                        );
                        ps.setLong(1, getNextId(con, "ATTENDANCE", "ATTENDANCE_ID"));
                        ps.setString(2, studentId);
                        ps.setLong(3, courseId);
                        ps.setInt(4, totalClasses);
                        ps.setInt(5, attended);
                        ps.setDouble(6, buildPercentage(attended, totalClasses));
                        ps.executeUpdate();
                        DBConnection.closeQuietly(ps);
                    }

                    refreshStudentSummary(con, studentId);
                }
            }

            con.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            rollbackQuietly(con);
            return false;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            resetAutoCommit(con);
            DBConnection.closeQuietly(con);
        }
    }

    private List<Map<String, Object>> getFacultyStudents(String username, Long courseId, Integer semester, String section) {
        List<Map<String, Object>> students = new ArrayList<Map<String, Object>>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            Long facultyId = resolveFacultyId(con, username);
            if (facultyId == null) {
                return students;
            }

            if (courseId == null || courseId.longValue() == 0L) {
                List<Map<String, Object>> courses = getAssignedCourses(con, facultyId.longValue());
                if (!courses.isEmpty()) {
                    courseId = Long.valueOf(longValue(courses.get(0).get("courseId")));
                }
            }
            if (courseId == null || courseId.longValue() == 0L) {
                return students;
            }

            String resolvedSection = normalizeSectionForDatabase(section, semester);
            String qualifiedSection = buildQualifiedSectionName(section, semester);
            String subjectName = resolveCourseName(con, courseId.longValue());

            System.out.println("Semester: " + (semester == null ? "" : semester));
            System.out.println("Section: " + section);
            System.out.println("Resolved Section: " + resolvedSection);
            System.out.println("Qualified Section: " + qualifiedSection);
            System.out.println("Subject: " + subjectName);

            String sql =
                "SELECT s.STUDENT_ID, " +
                "NVL(NULLIF(TRIM(s.NAME), ''), NVL(NULLIF(TRIM(u.USERNAME), ''), s.STUDENT_ID)) AS STUDENT_NAME, " +
                "NVL(NULLIF(TRIM(u.USERNAME), ''), s.STUDENT_ID) AS STUDENT_LABEL, " +
                "NVL(m.INTERNAL, 0) AS TEST1_SCORE, NVL(m.EXTERNAL, 0) AS TEST2_SCORE, NVL(m.TOTAL, 0) AS FINAL_SCORE, NVL(m.GRADE, ?) AS GRADE, " +
                "NVL(a.ATTENDED, 0) AS ATTENDED_CLASSES, NVL(a.TOTAL_CLASSES, 0) AS TOTAL_CLASSES, NVL(a.PERCENTAGE, 0) AS ATTENDANCE_PCT, " +
                "NVL(s.SECTION, 'N/A') AS SECTION_NAME, NVL(s.SEMESTER, 0) AS SEMESTER_VALUE " +
                "FROM FACULTY_COURSES fc " +
                "JOIN STUDENTS s ON 1 = 1 " +
                "LEFT JOIN USERS u ON u.USER_ID = s.USER_ID " +
                "LEFT JOIN MARKS m ON m.STUDENT_ID = s.STUDENT_ID AND m.COURSE_ID = fc.COURSE_ID " +
                "LEFT JOIN ATTENDANCE a ON a.STUDENT_ID = s.STUDENT_ID AND a.COURSE_ID = fc.COURSE_ID " +
                "WHERE fc.FACULTY_ID = ? AND fc.COURSE_ID = ? " +
                "AND (? IS NULL OR NVL(s.SEMESTER, 0) = ?) " +
                "AND (? IS NULL OR ? = '' OR UPPER(NVL(s.SECTION, 'N/A')) = UPPER(?) OR UPPER(NVL(s.SECTION, 'N/A')) = UPPER(?)) " +
                "ORDER BY " +
                "CASE " +
                "WHEN REGEXP_LIKE(NVL(NULLIF(TRIM(u.USERNAME), ''), s.STUDENT_ID), '^[A-Za-z]+[0-9]+$') " +
                "THEN TO_NUMBER(REGEXP_SUBSTR(NVL(NULLIF(TRIM(u.USERNAME), ''), s.STUDENT_ID), '[0-9]+$')) " +
                "WHEN REGEXP_LIKE(NVL(NULLIF(TRIM(u.USERNAME), ''), s.STUDENT_ID), '^[0-9]+$') " +
                "THEN TO_NUMBER(NVL(NULLIF(TRIM(u.USERNAME), ''), s.STUDENT_ID)) " +
                "ELSE 999999999 END, " +
                "UPPER(NVL(NULLIF(TRIM(u.USERNAME), ''), s.STUDENT_ID))";

            ps = con.prepareStatement(sql);
            ps.setString(1, StudentDAO.calculateGrade(0));
            ps.setLong(2, facultyId.longValue());
            ps.setLong(3, courseId.longValue());
            if (semester == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, semester.intValue());
                ps.setInt(5, semester.intValue());
            }
            ps.setString(6, resolvedSection);
            ps.setString(7, resolvedSection);
            ps.setString(8, resolvedSection);
            ps.setString(9, qualifiedSection);
            rs = ps.executeQuery();

            while (rs.next()) {
                double test1 = rs.getDouble("TEST1_SCORE");
                double test2 = rs.getDouble("TEST2_SCORE");
                double finalExam = rs.getDouble("FINAL_SCORE");
                double average = roundOneDecimal((test1 + test2 + finalExam) / 3.0);

                Map<String, Object> row = new HashMap<String, Object>();
                row.put("studentId", rs.getString("STUDENT_ID"));
                row.put("studentLabel", rs.getString("STUDENT_LABEL"));
                row.put("studentName", rs.getString("STUDENT_NAME"));
                row.put("test1", Double.valueOf(test1));
                row.put("test2", Double.valueOf(test2));
                row.put("finalExam", Double.valueOf(finalExam));
                row.put("average", Double.valueOf(average));
                row.put("grade", rs.getString("GRADE"));
                row.put("present", Integer.valueOf(rs.getInt("ATTENDED_CLASSES")));
                row.put("totalClasses", Integer.valueOf(rs.getInt("TOTAL_CLASSES")));
                row.put("attendancePct", Double.valueOf(rs.getDouble("ATTENDANCE_PCT")));
                row.put("status", rs.getDouble("ATTENDANCE_PCT") >= 75 ? "P" : "A");
                row.put("section", rs.getString("SECTION_NAME"));
                row.put("semester", Integer.valueOf(rs.getInt("SEMESTER_VALUE")));
                students.add(row);
            }
            System.out.println("Students count: " + students.size());
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }
        return students;
    }

    private Map<String, Object> getFacultyStats(Connection con, long facultyId, Integer semester, String section) throws Exception {
        Map<String, Object> stats = new HashMap<String, Object>();
        stats.put("totalStudents", Integer.valueOf(0));
        stats.put("classAverage", Double.valueOf(0));
        stats.put("attendancePct", Double.valueOf(0));
        stats.put("failCount", Integer.valueOf(0));
        stats.put("riskLevel", "Low");
        stats.put("marksImprovement", Double.valueOf(0));
        stats.put("attendanceChange", Double.valueOf(0));
        stats.put("gpaDifference", Double.valueOf(0));

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String resolvedSection = normalizeSectionForDatabase(section, semester);
            String qualifiedSection = buildQualifiedSectionName(section, semester);
            String sql =
                "SELECT COUNT(DISTINCT s.STUDENT_ID) AS TOTAL_STUDENTS, " +
                "NVL(ROUND(AVG(m.AVG_SCORE), 1), 0) AS AVG_MARKS, " +
                "NVL(ROUND(CASE WHEN SUM(NVL(a.TOTAL_CLASSES, 0)) = 0 THEN 0 ELSE (SUM(NVL(a.ATTENDED, 0)) * 100.0 / SUM(NVL(a.TOTAL_CLASSES, 0))) END, 1), 0) AS ATTENDANCE_PCT, " +
                "SUM(CASE WHEN NVL(m.AVG_SCORE, 0) < 60 THEN 1 ELSE 0 END) AS FAIL_COUNT " +
                "FROM FACULTY_COURSES fc " +
                "JOIN STUDENTS s ON 1 = 1 " +
                "LEFT JOIN (SELECT STUDENT_ID, COURSE_ID, ROUND((NVL(INTERNAL, 0) + NVL(EXTERNAL, 0) + NVL(TOTAL, 0)) / 3, 1) AS AVG_SCORE FROM MARKS) m " +
                "ON m.STUDENT_ID = s.STUDENT_ID AND m.COURSE_ID = fc.COURSE_ID " +
                "LEFT JOIN ATTENDANCE a ON a.STUDENT_ID = s.STUDENT_ID AND a.COURSE_ID = fc.COURSE_ID " +
                "WHERE fc.FACULTY_ID = ? " +
                "AND (? IS NULL OR NVL(s.SEMESTER, 0) = ?) " +
                "AND (? IS NULL OR ? = '' OR UPPER(NVL(s.SECTION, 'N/A')) = UPPER(?) OR UPPER(NVL(s.SECTION, 'N/A')) = UPPER(?))";

            ps = con.prepareStatement(sql);
            ps.setLong(1, facultyId);
            if (semester == null) {
                ps.setNull(2, java.sql.Types.INTEGER);
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, semester.intValue());
                ps.setInt(3, semester.intValue());
            }
            ps.setString(4, resolvedSection);
            ps.setString(5, resolvedSection);
            ps.setString(6, resolvedSection);
            ps.setString(7, qualifiedSection);
            rs = ps.executeQuery();
            if (rs.next()) {
                int totalStudents = rs.getInt("TOTAL_STUDENTS");
                double average = roundOneDecimal(rs.getDouble("AVG_MARKS"));
                double attendancePct = roundOneDecimal(rs.getDouble("ATTENDANCE_PCT"));
                int failCount = rs.getInt("FAIL_COUNT");
                int riskScore = calculateRiskScore(average, attendancePct);

                stats.put("totalStudents", Integer.valueOf(totalStudents));
                stats.put("classAverage", Double.valueOf(average));
                stats.put("attendancePct", Double.valueOf(attendancePct));
                stats.put("failCount", Integer.valueOf(failCount));
                stats.put("riskLevel", getRiskLabel(riskScore));
                stats.put("marksImprovement", Double.valueOf(roundOneDecimal(average - 70.0)));
                stats.put("attendanceChange", Double.valueOf(roundOneDecimal(attendancePct - 80.0)));
                stats.put("gpaDifference", Double.valueOf(roundOneDecimal((average / 10.0) - 7.0)));
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
        return stats;
    }

    private Long resolveFacultyId(Connection con, String username) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT f.FACULTY_ID FROM USERS u JOIN FACULTY f ON f.USER_ID = u.USER_ID WHERE UPPER(u.USERNAME) = UPPER(?)"
            );
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Long.valueOf(rs.getLong(1));
            }
            return null;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private String resolveFacultyName(Connection con, String username) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT NVL(f.NAME, u.USERNAME) FROM USERS u JOIN FACULTY f ON f.USER_ID = u.USER_ID WHERE UPPER(u.USERNAME) = UPPER(?)"
            );
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString(1);
            }
            return "Faculty";
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private String resolveCourseName(Connection con, long courseId) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COURSE_NAME FROM COURSES WHERE COURSE_ID = ?");
            ps.setLong(1, courseId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("COURSE_NAME");
            }
            return String.valueOf(courseId);
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private List<Map<String, Object>> getAssignedCourses(Connection con, long facultyId) throws Exception {
        List<Map<String, Object>> courses = new ArrayList<Map<String, Object>>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ensureDefaultCourses(con);
            ps = con.prepareStatement(
                "SELECT c.COURSE_ID, c.COURSE_NAME, NVL(c.DEPARTMENT, 'General') AS DEPARTMENT, NVL(c.CREDITS, 0) AS CREDITS " +
                "FROM FACULTY_COURSES fc JOIN COURSES c ON c.COURSE_ID = fc.COURSE_ID " +
                "WHERE fc.FACULTY_ID = ? ORDER BY c.COURSE_NAME"
            );
            ps.setLong(1, facultyId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new HashMap<String, Object>();
                row.put("courseId", Long.valueOf(rs.getLong("COURSE_ID")));
                row.put("courseName", rs.getString("COURSE_NAME"));
                row.put("courseDisplayName", buildCourseDisplayName(rs.getString("COURSE_NAME")));
                row.put("department", rs.getString("DEPARTMENT"));
                row.put("credits", Integer.valueOf(rs.getInt("CREDITS")));
                courses.add(row);
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
        return courses;
    }

    private List<Integer> getFacultySemesters(Connection con, long facultyId, Long courseId) throws Exception {
        return buildSemesterList();
    }

    private List<String> getFacultySections(Connection con, long facultyId, Long courseId, Integer semester) throws Exception {
        return buildSectionList();
    }

    private boolean hasFacultyCourse(Connection con, long facultyId, long courseId) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COUNT(*) FROM FACULTY_COURSES WHERE FACULTY_ID = ? AND COURSE_ID = ?");
            ps.setLong(1, facultyId);
            ps.setLong(2, courseId);
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private boolean isStudentAllowed(Connection con, long facultyId, long courseId, String studentId, Integer semester, String section) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String resolvedSection = normalizeSectionForDatabase(section, semester);
            String qualifiedSection = buildQualifiedSectionName(section, semester);
            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM FACULTY_COURSES fc " +
                "JOIN STUDENTS s ON 1 = 1 " +
                "WHERE fc.FACULTY_ID = ? AND fc.COURSE_ID = ? AND s.STUDENT_ID = ? " +
                "AND (? IS NULL OR NVL(s.SEMESTER, 0) = ?) " +
                "AND (? IS NULL OR ? = '' OR UPPER(NVL(s.SECTION, 'N/A')) = UPPER(?) OR UPPER(NVL(s.SECTION, 'N/A')) = UPPER(?))"
            );
            ps.setLong(1, facultyId);
            ps.setLong(2, courseId);
            ps.setString(3, studentId);
            if (semester == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, semester.intValue());
                ps.setInt(5, semester.intValue());
            }
            ps.setString(6, resolvedSection);
            ps.setString(7, resolvedSection);
            ps.setString(8, resolvedSection);
            ps.setString(9, qualifiedSection);
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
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
            ps.setLong(1, getNextId(con, "ENROLLMENTS", "ENROLL_ID"));
            ps.setString(2, studentId);
            ps.setLong(3, courseId);
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private void refreshStudentSummary(Connection con, String studentId) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            double avgMarks = 0.0;
            double attendancePct = 0.0;

            ps = con.prepareStatement(
                "SELECT NVL(ROUND(AVG((NVL(INTERNAL, 0) + NVL(EXTERNAL, 0) + NVL(TOTAL, 0)) / 3), 1), 0) AS AVG_MARKS " +
                "FROM MARKS WHERE STUDENT_ID = ?"
            );
            ps.setString(1, studentId);
            rs = ps.executeQuery();
            if (rs.next()) {
                avgMarks = rs.getDouble("AVG_MARKS");
            }
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);

            ps = con.prepareStatement(
                "SELECT NVL(ROUND(CASE WHEN SUM(NVL(TOTAL_CLASSES, 0)) = 0 THEN 0 ELSE (SUM(NVL(ATTENDED, 0)) * 100.0 / SUM(NVL(TOTAL_CLASSES, 0))) END, 1), 0) AS ATT_RATE " +
                "FROM ATTENDANCE WHERE STUDENT_ID = ?"
            );
            ps.setString(1, studentId);
            rs = ps.executeQuery();
            if (rs.next()) {
                attendancePct = rs.getDouble("ATT_RATE");
            }
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);

            int riskScore = calculateRiskScore(avgMarks, attendancePct);
            String riskLevel = getRiskLabel(riskScore);

            ps = con.prepareStatement(
                "UPDATE STUDENT_SUMMARY SET AVG_MARKS = ?, ATTENDANCE_PCT = ?, RISK_LEVEL = ?, LAST_UPDATED = SYSDATE WHERE STUDENT_ID = ?"
            );
            ps.setDouble(1, avgMarks);
            ps.setDouble(2, attendancePct);
            ps.setString(3, riskLevel.toUpperCase());
            ps.setString(4, studentId);
            int updated = ps.executeUpdate();
            DBConnection.closeQuietly(ps);

            if (updated == 0) {
                ps = con.prepareStatement(
                    "INSERT INTO STUDENT_SUMMARY (STUDENT_ID, AVG_MARKS, ATTENDANCE_PCT, RISK_LEVEL, LAST_UPDATED) VALUES (?, ?, ?, ?, SYSDATE)"
                );
                ps.setString(1, studentId);
                ps.setDouble(2, avgMarks);
                ps.setDouble(3, attendancePct);
                ps.setString(4, riskLevel.toUpperCase());
                ps.executeUpdate();
                DBConnection.closeQuietly(ps);
            }

            ps = con.prepareStatement(
                "UPDATE ADVISORY SET RISK_LEVEL = ?, SUGGESTION = ?, CREATED_AT = SYSDATE WHERE STUDENT_ID = ?"
            );
            ps.setString(1, riskLevel.toUpperCase());
            ps.setString(2, buildAdvisorySuggestion(avgMarks, attendancePct, riskLevel));
            ps.setString(3, studentId);
            updated = ps.executeUpdate();
            DBConnection.closeQuietly(ps);

            if (updated == 0) {
                ps = con.prepareStatement(
                    "INSERT INTO ADVISORY (ADVISORY_ID, STUDENT_ID, RISK_LEVEL, SUGGESTION, CREATED_AT) VALUES (?, ?, ?, ?, SYSDATE)"
                );
                ps.setLong(1, getNextId(con, "ADVISORY", "ADVISORY_ID"));
                ps.setString(2, studentId);
                ps.setString(3, riskLevel.toUpperCase());
                ps.setString(4, buildAdvisorySuggestion(avgMarks, attendancePct, riskLevel));
                ps.executeUpdate();
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private String buildAdvisorySuggestion(double average, double attendancePct, String riskLevel) {
        if ("High".equalsIgnoreCase(riskLevel)) {
            return "Immediate intervention required. Prioritize low-scoring subjects and improve attendance.";
        }
        if ("Medium".equalsIgnoreCase(riskLevel)) {
            return "Focused improvement recommended. Review weak subjects and maintain regular attendance.";
        }
        if (average >= 75 && attendancePct >= 80) {
            return "Good progress. Maintain your current study and attendance pattern.";
        }
        return "Stable performance. Continue weekly revision and steady attendance.";
    }

    private long getNextId(Connection con, String tableName, String columnName) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT NVL(MAX(" + columnName + "), 0) + 1 FROM " + tableName);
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

    private int calculateRiskScore(double average, double attendanceRate) {
        int score = (int) Math.round((100 - average) + (100 - attendanceRate));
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

    private double buildPercentage(int attended, int totalClasses) {
        if (totalClasses <= 0) {
            return 0;
        }
        return roundOneDecimal((attended * 100.0) / totalClasses);
    }

    private void rollbackQuietly(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void resetAutoCommit(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private long parseLong(String value) {
        try {
            return Long.parseLong(value == null ? "0" : value.trim());
        } catch (Exception e) {
            return 0L;
        }
    }

    private double parseDouble(String[] values, int index) {
        if (values == null || index >= values.length) {
            return 0.0;
        }
        try {
            return Double.parseDouble(values[index]);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private long longValue(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception e) {
            return 0L;
        }
    }

    private double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
