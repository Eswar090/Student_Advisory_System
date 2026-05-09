package com.student.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.student.db.DBConnection;

public class ProfileDAO {

    public Map<String, Object> getProfile(long userId, String role) {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("userId", Long.valueOf(userId));
        data.put("role", role == null ? "" : role.toUpperCase());
        data.put("displayRole", role == null ? "" : role.toLowerCase());
        data.put("referenceId", "");
        data.put("displayName", "EduPulse User");
        data.put("email", "");
        data.put("section", "--");
        data.put("semester", "--");
        data.put("subjects", "");
        data.put("profileType", "user");

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            loadBaseProfile(con, userId, data);

            if ("STUDENT".equalsIgnoreCase(role)) {
                loadStudentProfile(con, userId, data);
            } else if ("FACULTY".equalsIgnoreCase(role)) {
                loadFacultyProfile(con, userId, data);
            } else {
                data.put("profileType", "admin");
            }
        } catch (Exception e) {
            e.printStackTrace();
            data.put("error", e.getMessage());
        } finally {
            DBConnection.closeQuietly(con);
        }

        return data;
    }

    public String updateProfile(long userId, String role, String fullName, String email, String section, Integer semester, String subjects) {
        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            if ("STUDENT".equalsIgnoreCase(role)) {
                ps = con.prepareStatement(
                    "UPDATE STUDENTS SET NAME = ?, EMAIL = ?, SECTION = ?, SEMESTER = ? WHERE USER_ID = ?"
                );
                ps.setString(1, fullName);
                ps.setString(2, email);
                ps.setString(3, section);
                if (semester == null) {
                    ps.setNull(4, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(4, semester.intValue());
                }
                ps.setLong(5, userId);
                ps.executeUpdate();
                DBConnection.closeQuietly(ps);
            } else if ("FACULTY".equalsIgnoreCase(role)) {
                ps = con.prepareStatement(
                    "UPDATE FACULTY SET NAME = ?, EMAIL = ?, SUBJECTS = ? WHERE USER_ID = ?"
                );
                ps.setString(1, fullName);
                ps.setString(2, email);
                ps.setString(3, normalizeSubjects(subjects));
                ps.setLong(4, userId);
                ps.executeUpdate();
                DBConnection.closeQuietly(ps);

                ps = con.prepareStatement("UPDATE USERS SET USERNAME = ? WHERE USER_ID = ?");
                ps.setString(1, email);
                ps.setLong(2, userId);
                ps.executeUpdate();
                DBConnection.closeQuietly(ps);

                Long facultyId = resolveFacultyId(con, userId);
                if (facultyId != null) {
                    replaceFacultySubjects(con, facultyId.longValue(), subjects);
                }
            } else {
                ps = con.prepareStatement("UPDATE USERS SET USERNAME = ? WHERE USER_ID = ?");
                ps.setString(1, email);
                ps.setLong(2, userId);
                ps.executeUpdate();
                DBConnection.closeQuietly(ps);
            }

            con.commit();
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            rollbackQuietly(con);
            return "Unable to update profile: " + e.getMessage();
        } finally {
            DBConnection.closeQuietly(ps);
            resetAutoCommit(con);
            DBConnection.closeQuietly(con);
        }
    }

    public String changePassword(long userId, String currentPassword, String newPassword, String confirmPassword) {
        if (currentPassword == null || currentPassword.trim().isEmpty()
                || newPassword == null || newPassword.trim().isEmpty()
                || confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return "Please fill all password fields.";
        }
        if (!newPassword.equals(confirmPassword)) {
            return "New password and confirm password must match.";
        }

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement("SELECT PASSWORD FROM USERS WHERE USER_ID = ?");
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            if (!rs.next()) {
                return "User account not found.";
            }
            String savedPassword = rs.getString(1);
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);

            if (savedPassword == null || !savedPassword.equals(currentPassword)) {
                return "Current password is incorrect.";
            }

            ps = con.prepareStatement("UPDATE USERS SET PASSWORD = ? WHERE USER_ID = ?");
            ps.setString(1, newPassword);
            ps.setLong(2, userId);
            ps.executeUpdate();
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return "Unable to update password: " + e.getMessage();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }
    }

    public Map<String, String> getSessionState(long userId) {
        Map<String, String> state = new HashMap<String, String>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement(
                "SELECT u.USERNAME, UPPER(u.ROLE) AS ROLE, " +
                "CASE WHEN UPPER(u.ROLE) = 'ADMIN' THEN 'System Admin' " +
                "ELSE NVL(s.NAME, NVL(f.NAME, u.USERNAME)) END AS DISPLAY_NAME, " +
                "TO_CHAR(s.STUDENT_ID) AS STUDENT_REF, TO_CHAR(f.FACULTY_ID) AS FACULTY_REF " +
                "FROM USERS u " +
                "LEFT JOIN STUDENTS s ON s.USER_ID = u.USER_ID " +
                "LEFT JOIN FACULTY f ON f.USER_ID = u.USER_ID " +
                "WHERE u.USER_ID = ?"
            );
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                String role = rs.getString("ROLE");
                String username = rs.getString("USERNAME");
                state.put("username", rs.getString("USERNAME"));
                state.put("role", role);
                state.put("displayName", rs.getString("DISPLAY_NAME"));
                state.put("referenceId", "STUDENT".equalsIgnoreCase(role) ? rs.getString("STUDENT_REF") : rs.getString("FACULTY_REF"));
                state.put("profileSummary", buildProfileSummary(con, userId, role));

                if ("STUDENT".equalsIgnoreCase(role)
                        && (isBlank(state.get("displayName")) || isBlank(state.get("referenceId")))) {
                    Map<String, Object> fallbackStudent = loadStudentProfileByUser(con, userId, username);
                    if (!fallbackStudent.isEmpty()) {
                        state.put("displayName", stringValue(fallbackStudent.get("displayName"), username));
                        state.put("referenceId", stringValue(fallbackStudent.get("referenceId"), rs.getString("STUDENT_REF")));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }
        return state;
    }

    private void loadBaseProfile(Connection con, long userId, Map<String, Object> data) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT USERNAME, UPPER(ROLE) AS ROLE FROM USERS WHERE USER_ID = ?");
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                data.put("username", rs.getString("USERNAME"));
                data.put("role", rs.getString("ROLE"));
                data.put("displayRole", rs.getString("ROLE").toLowerCase());
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private void loadStudentProfile(Connection con, long userId, Map<String, Object> data) throws Exception {
        String username = data.get("username") != null ? String.valueOf(data.get("username")) : "";
        Map<String, Object> student = loadStudentProfileByUser(con, userId, username);
        if (!student.isEmpty()) {
            data.putAll(student);
        }
    }

    private Map<String, Object> loadStudentProfileByUser(Connection con, long userId, String username) throws Exception {
        Map<String, Object> student = new HashMap<String, Object>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT STUDENT_ID, NVL(NAME, NVL(?, 'Student')) AS NAME, NVL(EMAIL, '') AS EMAIL, " +
                "NVL(SECTION, '--') AS SECTION, NVL(TO_CHAR(SEMESTER), '--') AS SEMESTER_VALUE " +
                "FROM STUDENTS " +
                "WHERE USER_ID = ? OR UPPER(STUDENT_ID) = UPPER(?) " +
                "ORDER BY CASE WHEN USER_ID = ? THEN 0 ELSE 1 END"
            );
            ps.setString(1, username);
            ps.setLong(2, userId);
            ps.setString(3, username);
            ps.setLong(4, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                student.put("referenceId", rs.getString("STUDENT_ID"));
                student.put("displayName", rs.getString("NAME"));
                student.put("email", rs.getString("EMAIL"));
                student.put("section", rs.getString("SECTION"));
                student.put("semester", rs.getString("SEMESTER_VALUE"));
                student.put("profileType", "student");
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
        return student;
    }

    private void loadFacultyProfile(Connection con, long userId, Map<String, Object> data) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT f.FACULTY_ID, NVL(f.NAME, 'Faculty') AS NAME, NVL(f.EMAIL, u.USERNAME) AS EMAIL, " +
                "NVL(f.SUBJECTS, NVL(LISTAGG(c.COURSE_NAME, ', ') WITHIN GROUP (ORDER BY c.COURSE_NAME), '')) AS SUBJECTS " +
                "FROM USERS u JOIN FACULTY f ON f.USER_ID = u.USER_ID " +
                "LEFT JOIN FACULTY_COURSES fc ON fc.FACULTY_ID = f.FACULTY_ID " +
                "LEFT JOIN COURSES c ON c.COURSE_ID = fc.COURSE_ID " +
                "WHERE u.USER_ID = ? " +
                "GROUP BY f.FACULTY_ID, f.NAME, f.EMAIL, f.SUBJECTS, u.USERNAME"
            );
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                data.put("referenceId", "FAC-" + rs.getLong("FACULTY_ID"));
                data.put("displayName", rs.getString("NAME"));
                data.put("email", rs.getString("EMAIL"));
                data.put("subjects", rs.getString("SUBJECTS"));
                data.put("profileType", "faculty");
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private String buildProfileSummary(Connection con, long userId, String role) throws Exception {
        if ("FACULTY".equalsIgnoreCase(role)) {
            PreparedStatement ps = null;
            ResultSet rs = null;
            try {
                ps = con.prepareStatement(
                    "SELECT COUNT(fc.COURSE_ID) AS SUBJECT_COUNT, " +
                    "NVL(f.SUBJECTS, NVL(LISTAGG(c.COURSE_NAME, ', ') WITHIN GROUP (ORDER BY c.COURSE_NAME), 'No subjects assigned yet')) AS SUBJECTS, " +
                    "NVL((SELECT COUNT(DISTINCT e.STUDENT_ID) FROM FACULTY_COURSES fc2 JOIN ENROLLMENTS e ON e.COURSE_ID = fc2.COURSE_ID WHERE fc2.FACULTY_ID = f.FACULTY_ID), 0) AS TOTAL_STUDENTS " +
                    "FROM FACULTY f LEFT JOIN FACULTY_COURSES fc ON fc.FACULTY_ID = f.FACULTY_ID " +
                    "LEFT JOIN COURSES c ON c.COURSE_ID = fc.COURSE_ID " +
                    "WHERE f.USER_ID = ? GROUP BY f.FACULTY_ID, f.SUBJECTS"
                );
                ps.setLong(1, userId);
                rs = ps.executeQuery();
                if (rs.next()) {
                    return "Subjects handled: " + rs.getInt("SUBJECT_COUNT")
                        + "<br>Subjects: " + rs.getString("SUBJECTS")
                        + "<br>Total students: " + rs.getInt("TOTAL_STUDENTS");
                }
            } finally {
                DBConnection.closeQuietly(rs);
                DBConnection.closeQuietly(ps);
            }
            return "Subjects handled: 0<br>Subjects: No subjects assigned yet<br>Total students: 0";
        }

        if ("STUDENT".equalsIgnoreCase(role)) {
            PreparedStatement ps = null;
            ResultSet rs = null;
            try {
                ps = con.prepareStatement(
                    "SELECT NVL(ROUND(AVG((NVL(m.INTERNAL, 0) + NVL(m.EXTERNAL, 0) + NVL(m.TOTAL, 0)) / 3), 1), 0) AS AVG_MARKS, NVL(ROUND(AVG(a.PERCENTAGE), 1), 0) AS ATTENDANCE_PCT " +
                    "FROM STUDENTS s LEFT JOIN MARKS m ON m.STUDENT_ID = s.STUDENT_ID " +
                    "LEFT JOIN ATTENDANCE a ON a.STUDENT_ID = s.STUDENT_ID WHERE s.USER_ID = ?"
                );
                ps.setLong(1, userId);
                rs = ps.executeQuery();
                if (rs.next()) {
                    return "Average: " + rs.getDouble("AVG_MARKS")
                        + "<br>Attendance: " + rs.getDouble("ATTENDANCE_PCT") + "%";
                }
            } finally {
                DBConnection.closeQuietly(rs);
                DBConnection.closeQuietly(ps);
            }
            return "";
        }

        return "Administrator access enabled";
    }

    private Long resolveFacultyId(Connection con, long userId) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT FACULTY_ID FROM FACULTY WHERE USER_ID = ?");
            ps.setLong(1, userId);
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

    private void replaceFacultySubjects(Connection con, long facultyId, String subjects) throws Exception {
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement("UPDATE FACULTY SET SUBJECTS = ? WHERE FACULTY_ID = ?");
            ps.setString(1, normalizeSubjects(subjects));
            ps.setLong(2, facultyId);
            ps.executeUpdate();
            DBConnection.closeQuietly(ps);

            ps = con.prepareStatement("DELETE FROM FACULTY_COURSES WHERE FACULTY_ID = ?");
            ps.setLong(1, facultyId);
            ps.executeUpdate();
            DBConnection.closeQuietly(ps);

            Set<String> subjectNames = parseSubjects(subjects);
            for (String subjectName : subjectNames) {
                long courseId = resolveOrCreateCourse(con, subjectName);
                ps = con.prepareStatement("INSERT INTO FACULTY_COURSES (ID, FACULTY_ID, COURSE_ID) VALUES (?, ?, ?)");
                ps.setLong(1, getNextId(con, "FACULTY_COURSES", "ID"));
                ps.setLong(2, facultyId);
                ps.setLong(3, courseId);
                ps.executeUpdate();
                DBConnection.closeQuietly(ps);
            }
        } finally {
            DBConnection.closeQuietly(ps);
        }
    }

    private String normalizeSubjects(String subjects) {
        Set<String> values = parseSubjects(subjects);
        if (values.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(value);
        }
        return builder.toString();
    }

    private long resolveOrCreateCourse(Connection con, String subjectName) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COURSE_ID FROM COURSES WHERE UPPER(COURSE_NAME) = UPPER(?)");
            ps.setString(1, subjectName);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);

            long courseId = getNextId(con, "COURSES", "COURSE_ID");
            ps = con.prepareStatement("INSERT INTO COURSES (COURSE_ID, COURSE_NAME, DEPARTMENT, CREDITS) VALUES (?, ?, ?, ?)");
            ps.setLong(1, courseId);
            ps.setString(2, subjectName);
            ps.setString(3, "General");
            ps.setInt(4, 4);
            ps.executeUpdate();
            return courseId;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private Set<String> parseSubjects(String subjects) {
        Set<String> values = new LinkedHashSet<String>();
        if (subjects == null || subjects.trim().isEmpty()) {
            return values;
        }
        String[] parts = subjects.split(",");
        for (int i = 0; i < parts.length; i++) {
            String value = parts[i] == null ? "" : parts[i].replaceAll("[<>\"']", "").trim();
            if (!value.isEmpty()) {
                values.add(value);
            }
        }
        return values;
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

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String stringValue(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? fallback : text;
    }
}
