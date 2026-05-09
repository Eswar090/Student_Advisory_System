package com.student.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.student.db.DBConnection;

public class BulkStudentImportDAO {

    private static final String[][] STUDENT_DATA = new String[][] {
        {"STU001", "Aarav Reddy"},
        {"STU002", "Vihaan Rao"},
        {"STU003", "Ishaan Mehta"},
        {"STU004", "Rohan Verma"},
        {"STU005", "Aditya Naidu"},
        {"STU006", "Rahul Gupta"},
        {"STU007", "Karthik Yadav"},
        {"STU008", "Nikhil Sharma"},
        {"STU009", "Sanjay Iyer"},
        {"STU010", "Tejas Kumar"},
        {"STU011", "Maya Kapoor"},
        {"STU012", "Aisha Pillai"},
        {"STU013", "Saanvi Joshi"},
        {"STU014", "Ananya Bose"},
        {"STU015", "Kavya Patel"},
        {"STU016", "Nitya Singh"},
        {"STU017", "Priya Das"},
        {"STU018", "Ritika Jain"},
        {"STU019", "Sneha Mishra"},
        {"STU020", "Diya Chowdhury"},
        {"STU021", "Aarav Reddy"},
        {"STU022", "Vihaan Rao"},
        {"STU023", "Ishaan Mehta"},
        {"STU024", "Rohan Verma"},
        {"STU025", "Aditya Naidu"},
        {"STU026", "Rahul Gupta"},
        {"STU027", "Karthik Yadav"},
        {"STU028", "Nikhil Sharma"},
        {"STU029", "Sanjay Iyer"},
        {"STU030", "Tejas Kumar"},
        {"STU031", "Maya Kapoor"},
        {"STU032", "Aisha Pillai"},
        {"STU033", "Saanvi Joshi"},
        {"STU034", "Ananya Bose"},
        {"STU035", "Kavya Patel"},
        {"STU036", "Nitya Singh"},
        {"STU037", "Priya Das"},
        {"STU038", "Ritika Jain"},
        {"STU039", "Sneha Mishra"},
        {"STU040", "Diya Chowdhury"},
        {"STU041", "Aarav Reddy"},
        {"STU042", "Vihaan Rao"},
        {"STU043", "Ishaan Mehta"},
        {"STU044", "Rohan Verma"},
        {"STU045", "Aditya Naidu"},
        {"STU046", "Rahul Gupta"},
        {"STU047", "Karthik Yadav"},
        {"STU048", "Nikhil Sharma"},
        {"STU049", "Sanjay Iyer"},
        {"STU050", "Tejas Kumar"},
        {"STU051", "Maya Kapoor"},
        {"STU052", "Aisha Pillai"},
        {"STU053", "Saanvi Joshi"},
        {"STU054", "Ananya Bose"},
        {"STU055", "Kavya Patel"},
        {"STU056", "Nitya Singh"},
        {"STU057", "Priya Das"},
        {"STU058", "Ritika Jain"},
        {"STU059", "Sneha Mishra"},
        {"STU060", "Diya Chowdhury"}
    };

    public int seedSemester4Cse4AStudents() throws Exception {
        Connection con = null;
        int processed = 0;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            Long sectionId = findSectionId(con, "CSE-4A");
            if (sectionId == null) {
                throw new Exception("SECTION_NAME CSE-4A not found in SECTIONS.");
            }

            for (int i = 0; i < STUDENT_DATA.length; i++) {
                String rollNumber = STUDENT_DATA[i][0];
                String fullName = STUDENT_DATA[i][1];
                upsertStudent(con, sectionId.longValue(), rollNumber, fullName);
                processed++;
            }

            con.commit();
            return processed;
        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            DBConnection.closeQuietly(con);
        }
    }

    private void upsertStudent(Connection con, long sectionId, String rollNumber, String fullName) throws Exception {
        Long userId = findExistingUserId(con, rollNumber);
        if (userId == null) {
            userId = Long.valueOf(nextUserId(con));
            insertUser(con, userId.longValue(), rollNumber);
        } else {
            updateUser(con, userId.longValue(), rollNumber);
        }

        Long studentId = findExistingStudentId(con, userId.longValue(), rollNumber);
        if (studentId == null) {
            studentId = Long.valueOf(nextStudentId(con));
            insertStudent(con, studentId.longValue(), userId.longValue(), rollNumber, fullName, buildEmail(fullName), sectionId);
        } else {
            updateStudent(con, studentId.longValue(), userId.longValue(), rollNumber, fullName, buildEmail(fullName), sectionId);
        }
    }

    private Long findSectionId(Connection con, String sectionName) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT MIN(SECTION_ID) FROM SECTIONS WHERE UPPER(SECTION_NAME) = UPPER(?)");
            ps.setString(1, sectionName);
            rs = ps.executeQuery();
            if (rs.next()) {
                long value = rs.getLong(1);
                return rs.wasNull() ? null : Long.valueOf(value);
            }
            return null;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private Long findExistingUserId(Connection con, String username) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT USER_ID FROM USERS WHERE USERNAME = ?");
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

    private Long findExistingStudentId(Connection con, long userId, String rollNumber) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT STUDENT_ID FROM STUDENTS WHERE USER_ID = ? OR ROLL_NUMBER = ?");
            ps.setLong(1, userId);
            ps.setString(2, rollNumber);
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

    private void insertUser(Connection con, long userId, String username) throws Exception {
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement("INSERT INTO USERS (USER_ID, USERNAME, PASSWORD, ROLE) VALUES (?, ?, ?, ?)");
            ps.setLong(1, userId);
            ps.setString(2, username);
            ps.setString(3, "eswar123");
            ps.setString(4, "STUDENT");
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(ps);
        }
    }

    private void updateUser(Connection con, long userId, String username) throws Exception {
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement("UPDATE USERS SET USERNAME = ?, PASSWORD = ?, ROLE = ? WHERE USER_ID = ?");
            ps.setString(1, username);
            ps.setString(2, "eswar123");
            ps.setString(3, "STUDENT");
            ps.setLong(4, userId);
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(ps);
        }
    }

    private void insertStudent(Connection con, long studentId, long userId, String rollNumber, String fullName, String email, long sectionId) throws Exception {
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(
                "INSERT INTO STUDENTS (STUDENT_ID, USER_ID, ROLL_NUMBER, FULL_NAME, EMAIL, SECTION_ID, SEMESTER) VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setLong(1, studentId);
            ps.setLong(2, userId);
            ps.setString(3, rollNumber);
            ps.setString(4, fullName);
            ps.setString(5, email);
            ps.setLong(6, sectionId);
            ps.setInt(7, 4);
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(ps);
        }
    }

    private void updateStudent(Connection con, long studentId, long userId, String rollNumber, String fullName, String email, long sectionId) throws Exception {
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(
                "UPDATE STUDENTS SET USER_ID = ?, ROLL_NUMBER = ?, FULL_NAME = ?, EMAIL = ?, SECTION_ID = ?, SEMESTER = ? WHERE STUDENT_ID = ?"
            );
            ps.setLong(1, userId);
            ps.setString(2, rollNumber);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setLong(5, sectionId);
            ps.setInt(6, 4);
            ps.setLong(7, studentId);
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(ps);
        }
    }

    private long nextUserId(Connection con) throws Exception {
        if (sequenceExists(con, "USERS_SEQ")) {
            return nextSequenceValue(con, "USERS_SEQ");
        }
        return nextMaxValue(con, "SELECT NVL(MAX(USER_ID), 0) + 1 FROM USERS");
    }

    private long nextStudentId(Connection con) throws Exception {
        if (sequenceExists(con, "STUDENTS_SEQ")) {
            return nextSequenceValue(con, "STUDENTS_SEQ");
        }
        return nextMaxValue(con, "SELECT NVL(MAX(STUDENT_ID), 0) + 1 FROM STUDENTS");
    }

    private boolean sequenceExists(Connection con, String sequenceName) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COUNT(*) FROM USER_SEQUENCES WHERE SEQUENCE_NAME = UPPER(?)");
            ps.setString(1, sequenceName);
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private long nextSequenceValue(Connection con, String sequenceName) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        String sql;
        if ("USERS_SEQ".equalsIgnoreCase(sequenceName)) {
            sql = "SELECT USERS_SEQ.NEXTVAL FROM DUAL";
        } else if ("STUDENTS_SEQ".equalsIgnoreCase(sequenceName)) {
            sql = "SELECT STUDENTS_SEQ.NEXTVAL FROM DUAL";
        } else {
            throw new IllegalArgumentException("Unsupported sequence: " + sequenceName);
        }
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            throw new Exception("No value returned from sequence " + sequenceName);
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private long nextMaxValue(Connection con, String sql) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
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

    private String buildEmail(String fullName) {
        return fullName.toLowerCase().replace(" ", "") + "@gmail.com";
    }
}
