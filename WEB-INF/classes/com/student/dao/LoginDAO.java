package com.student.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.student.db.DBConnection;
import com.student.model.AuthUser;

public class LoginDAO {

    public String checkLogin(String username, String password) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        String role = null;

        try {
            if (username == null || password == null) {
                return null;
            }

            con = DBConnection.getConnection();
            String query = "SELECT ROLE FROM USERS WHERE UPPER(USERNAME) = UPPER(?) AND PASSWORD = ?";
            ps = con.prepareStatement(query);
            ps.setString(1, username.trim());
            ps.setString(2, password.trim());
            rs = ps.executeQuery();

            if (rs.next()) {
                String dbRole = rs.getString("ROLE");
                role = dbRole == null ? null : dbRole.trim().toUpperCase();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }

        return role;
    }

    public AuthUser loadUserProfile(String username, String role) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            if (username == null || username.trim().isEmpty()) {
                return null;
            }

            con = DBConnection.getConnection();
            ps = con.prepareStatement(
                "SELECT USER_ID, USERNAME, UPPER(ROLE) AS ROLE " +
                "FROM USERS WHERE UPPER(USERNAME) = UPPER(?)"
            );
            ps.setString(1, username.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                AuthUser user = new AuthUser();
                user.setUserId(rs.getLong("USER_ID"));
                user.setUsername(rs.getString("USERNAME"));
                String effectiveRole = role != null && !role.trim().isEmpty() ? role.trim().toUpperCase() : rs.getString("ROLE");
                user.setRole(effectiveRole == null ? null : effectiveRole.trim().toUpperCase());
                try {
                    hydrateUserProfile(con, user);
                } catch (Exception hydrateEx) {
                    hydrateEx.printStackTrace();
                }
                if (user.getDisplayName() == null || user.getDisplayName().trim().isEmpty()) {
                    user.setDisplayName(user.getUsername());
                }
                try {
                    user.setProfileSummary(buildProfileSummary(con, user));
                } catch (Exception summaryEx) {
                    summaryEx.printStackTrace();
                    user.setProfileSummary("");
                }
                return user;
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }
    }

    private void hydrateUserProfile(Connection con, AuthUser user) throws Exception {
        if (user == null) {
            return;
        }

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            user.setDisplayName("System Admin");
            user.setReferenceId(null);
            return;
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            if ("STUDENT".equalsIgnoreCase(user.getRole())) {
                ps = con.prepareStatement(
                    "SELECT STUDENT_ID, NVL(NAME, ?) AS NAME " +
                    "FROM STUDENTS " +
                    "WHERE USER_ID = ? OR UPPER(STUDENT_ID) = UPPER(?) " +
                    "ORDER BY CASE WHEN USER_ID = ? THEN 0 ELSE 1 END"
                );
                ps.setString(1, user.getUsername());
                ps.setLong(2, user.getUserId());
                ps.setString(3, user.getUsername());
                ps.setLong(4, user.getUserId());
                rs = ps.executeQuery();
                if (rs.next()) {
                    user.setReferenceId(rs.getString("STUDENT_ID"));
                    user.setDisplayName(rs.getString("NAME"));
                }
            } else if ("FACULTY".equalsIgnoreCase(user.getRole())) {
                ps = con.prepareStatement("SELECT FACULTY_ID, NAME FROM FACULTY WHERE USER_ID = ?");
                ps.setLong(1, user.getUserId());
                rs = ps.executeQuery();
                if (rs.next()) {
                    user.setReferenceId(String.valueOf(rs.getLong("FACULTY_ID")));
                    user.setDisplayName(rs.getString("NAME"));
                }
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }

        if (user.getDisplayName() == null || user.getDisplayName().trim().isEmpty()) {
            user.setDisplayName(user.getUsername());
        }
    }

    private String buildProfileSummary(Connection con, AuthUser user) throws Exception {
        if (user == null) {
            return "";
        }
        if ("FACULTY".equalsIgnoreCase(user.getRole())) {
            return buildFacultySummary(con, user.getReferenceId());
        }
        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            return buildStudentSummary(con, user.getReferenceId());
        }
        return "Administrator access enabled";
    }

    private String buildFacultySummary(Connection con, String facultyRef) throws Exception {
        if (facultyRef == null || facultyRef.trim().isEmpty()) {
            return "";
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT COUNT(fc.COURSE_ID) AS SUBJECT_COUNT, " +
                "NVL(f.SUBJECTS, NVL(LISTAGG(c.COURSE_NAME, ', ') WITHIN GROUP (ORDER BY c.COURSE_NAME), 'No subjects assigned yet')) AS SUBJECTS, " +
                "NVL((SELECT COUNT(DISTINCT e.STUDENT_ID) FROM FACULTY_COURSES fc2 " +
                "JOIN ENROLLMENTS e ON e.COURSE_ID = fc2.COURSE_ID WHERE fc2.FACULTY_ID = f.FACULTY_ID), 0) AS TOTAL_STUDENTS " +
                "FROM FACULTY f LEFT JOIN FACULTY_COURSES fc ON fc.FACULTY_ID = f.FACULTY_ID " +
                "LEFT JOIN COURSES c ON c.COURSE_ID = fc.COURSE_ID " +
                "WHERE f.FACULTY_ID = ? GROUP BY f.FACULTY_ID, f.SUBJECTS"
            );
            ps.setLong(1, Long.parseLong(facultyRef));
            rs = ps.executeQuery();
            if (rs.next()) {
                return "Subjects handled: " + rs.getInt("SUBJECT_COUNT")
                    + "<br>Subjects: " + rs.getString("SUBJECTS")
                    + "<br>Total students: " + rs.getInt("TOTAL_STUDENTS");
            }
            return "Subjects handled: 0<br>Subjects: No subjects assigned yet<br>Total students: 0";
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private String buildStudentSummary(Connection con, String studentRef) throws Exception {
        if (studentRef == null || studentRef.trim().isEmpty()) {
            return "";
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT NVL(ROUND(AVG((NVL(m.INTERNAL, 0) + NVL(m.EXTERNAL, 0) + NVL(m.TOTAL, 0)) / 3), 1), 0) AS AVG_MARKS, " +
                "NVL(ROUND(AVG(a.PERCENTAGE), 1), 0) AS ATTENDANCE_PCT " +
                "FROM STUDENTS s " +
                "LEFT JOIN MARKS m ON m.STUDENT_ID = s.STUDENT_ID " +
                "LEFT JOIN ATTENDANCE a ON a.STUDENT_ID = s.STUDENT_ID " +
                "WHERE s.STUDENT_ID = ?"
            );
            ps.setString(1, studentRef);
            rs = ps.executeQuery();
            if (rs.next()) {
                return "Average: " + rs.getDouble("AVG_MARKS")
                    + "<br>Attendance: " + rs.getDouble("ATTENDANCE_PCT") + "%";
            }
            return "";
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private void ensureDefaultAdminAccount(Connection con) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COUNT(*) FROM USERS WHERE UPPER(ROLE) = 'ADMIN'");
            rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }

        long nextUserId = getNextUserId(con);
        try {
            ps = con.prepareStatement("INSERT INTO USERS (USER_ID, USERNAME, PASSWORD, ROLE) VALUES (?, ?, ?, ?)");
            ps.setLong(1, nextUserId);
            ps.setString(2, "admin@ssplas.edu");
            ps.setString(3, "admin123");
            ps.setString(4, "ADMIN");
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(ps);
        }
    }

    private long getNextUserId(Connection con) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT USERS_SEQ.NEXTVAL FROM DUAL");
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            throw new Exception("Unable to fetch USERS_SEQ.NEXTVAL");
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }
}
