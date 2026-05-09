package com.student.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.student.db.DBConnection;
import com.student.model.RegistrationResult;

public class RegisterDAO {

    private static final Set<String> SEMESTER_FOUR_COURSES = new HashSet<String>(Arrays.asList(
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
    ));

    public List<String> getAvailableCourseNames() {
        List<String> courseNames = new ArrayList<String>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.getConnection();
            ps = con.prepareStatement("SELECT COURSE_NAME FROM COURSES ORDER BY COURSE_NAME");
            rs = ps.executeQuery();
            while (rs.next()) {
                courseNames.add(rs.getString("COURSE_NAME"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
            DBConnection.closeQuietly(con);
        }
        return courseNames;
    }

    public boolean userExists(String username) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            return userExists(con, username);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.closeQuietly(con);
        }
    }

    public boolean emailExists(String email) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            return emailExists(con, email);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.closeQuietly(con);
        }
    }

    public RegistrationResult registerUser(String role, String username, String fullName, String email,
                                           String password, String section, Integer semester, String facultySubjects) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            cleanupOrphanUser(con, role, username);

            if (userExists(con, username)) {
                return new RegistrationResult(false, "Username already exists. Please use another login.");
            }
            if (emailExists(con, email)) {
                return new RegistrationResult(false, "Email already exists. Please use another email.");
            }

            long userId = getNextValue(con, "USERS_SEQ");
            ps = con.prepareStatement("INSERT INTO USERS (USER_ID, USERNAME, PASSWORD, ROLE) VALUES (?, ?, ?, ?)");
            ps.setLong(1, userId);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.executeUpdate();
            DBConnection.closeQuietly(ps);

            Long persistedUserId = fetchUserIdByUsername(con, username);
            if (persistedUserId == null) {
                throw new Exception("Failed to retrieve USER_ID after USERS insert.");
            }
            userId = persistedUserId.longValue();

            if ("STUDENT".equalsIgnoreCase(role)) {
                String studentId = username == null ? null : username.trim().toUpperCase();
                ps = con.prepareStatement(
                    "INSERT INTO STUDENTS " +
                    "(STUDENT_ID, USER_ID, NAME, EMAIL, DEPARTMENT, YEAR, SECTION, SEMESTER) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                );
                ps.setString(1, studentId);
                ps.setLong(2, userId);
                ps.setString(3, fullName);
                ps.setString(4, email);
                ps.setString(5, deriveDepartment(section));
                Integer academicYear = deriveAcademicYear(semester);
                if (academicYear == null) {
                    ps.setNull(6, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(6, academicYear.intValue());
                }
                ps.setString(7, normalizeSection(section));
                if (semester == null) {
                    ps.setNull(8, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(8, semester.intValue());
                }
                int insertedStudentRows = ps.executeUpdate();
                if (insertedStudentRows != 1) {
                    throw new Exception("STUDENTS insert failed.");
                }
                DBConnection.closeQuietly(ps);

                ensureStudentEnrollments(con, studentId, semester);
            } else if ("FACULTY".equalsIgnoreCase(role)) {
                long facultyPk = getNextValue(con, "FACULTY_SEQ");
                ps = con.prepareStatement(
                    "INSERT INTO FACULTY (FACULTY_ID, USER_ID, NAME, EMAIL, SUBJECTS) VALUES (?, ?, ?, ?, ?)"
                );
                ps.setLong(1, facultyPk);
                ps.setLong(2, userId);
                ps.setString(3, fullName);
                ps.setString(4, email);
                ps.setString(5, normalizeSubjects(facultySubjects));
                int insertedFacultyRows = ps.executeUpdate();
                if (insertedFacultyRows != 1) {
                    throw new Exception("FACULTY insert failed.");
                }
                DBConnection.closeQuietly(ps);

                assignFacultySubjects(con, facultyPk, facultySubjects);
            }

            con.commit();
            return new RegistrationResult(true, "Registration completed successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            return new RegistrationResult(false, "Registration failed: " + e.getMessage());
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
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

    private void assignFacultySubjects(Connection con, long facultyId, String facultySubjects) throws Exception {
        Set<String> subjects = parseSubjects(facultySubjects);
        if (subjects.isEmpty()) {
            return;
        }

        for (String subject : subjects) {
            long courseId = resolveOrCreateCourse(con, subject);
            linkFacultyCourse(con, facultyId, courseId);
            syncStudentEnrollmentsForCourse(con, courseId);
        }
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

    private void linkFacultyCourse(Connection con, long facultyId, long courseId) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COUNT(*) FROM FACULTY_COURSES WHERE FACULTY_ID = ? AND COURSE_ID = ?");
            ps.setLong(1, facultyId);
            ps.setLong(2, courseId);
            rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);

            ps = con.prepareStatement("INSERT INTO FACULTY_COURSES (ID, FACULTY_ID, COURSE_ID) VALUES (?, ?, ?)");
            ps.setLong(1, getNextId(con, "FACULTY_COURSES", "ID"));
            ps.setLong(2, facultyId);
            ps.setLong(3, courseId);
            ps.executeUpdate();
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

    private void syncStudentEnrollmentsForCourse(Connection con, long courseId) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COURSE_NAME, NVL(DEPARTMENT, '') AS DEPARTMENT FROM COURSES WHERE COURSE_ID = ?");
            ps.setLong(1, courseId);
            rs = ps.executeQuery();
            if (!rs.next()) {
                return;
            }

            String courseName = rs.getString("COURSE_NAME");
            String department = rs.getString("DEPARTMENT");
            Integer semester = inferSemester(courseName, department);
            if (semester == null) {
                return;
            }

            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);

            ps = con.prepareStatement("SELECT STUDENT_ID FROM STUDENTS WHERE NVL(SEMESTER, 0) = ?");
            ps.setInt(1, semester.intValue());
            rs = ps.executeQuery();
            while (rs.next()) {
                ensureEnrollment(con, rs.getString("STUDENT_ID"), courseId);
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
            ps.setLong(1, getNextId(con, "ENROLLMENTS", "ENROLL_ID"));
            ps.setString(2, studentId);
            ps.setLong(3, courseId);
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private String normalizeSection(String section) {
        return section == null ? null : section.trim().toUpperCase();
    }

    private String deriveDepartment(String section) {
        String normalizedSection = normalizeSection(section);
        if (normalizedSection == null || normalizedSection.isEmpty()) {
            return "General";
        }
        int dashIndex = normalizedSection.indexOf('-');
        if (dashIndex > 0) {
            return normalizedSection.substring(0, dashIndex);
        }
        return normalizedSection;
    }

    private Integer deriveAcademicYear(Integer semester) {
        if (semester == null || semester.intValue() <= 0) {
            return null;
        }
        return Integer.valueOf(((semester.intValue() - 1) / 2) + 1);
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
        if (SEMESTER_FOUR_COURSES.contains(normalizedCourseName)) {
            return Integer.valueOf(4);
        }
        return null;
    }

    private boolean userExists(Connection con, String username) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT COUNT(*) FROM USERS WHERE UPPER(USERNAME) = UPPER(?)");
            ps.setString(1, username.trim());
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private Long fetchUserIdByUsername(Connection con, String username) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT USER_ID FROM USERS WHERE UPPER(USERNAME) = UPPER(?)");
            ps.setString(1, username.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                return Long.valueOf(rs.getLong("USER_ID"));
            }
            return null;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private void cleanupOrphanUser(Connection con, String role, String username) throws Exception {
        Long existingUserId = fetchUserIdByUsername(con, username);
        if (existingUserId == null) {
            return;
        }

        if (hasLinkedProfile(con, existingUserId.longValue(), role)) {
            return;
        }

        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement("DELETE FROM USERS WHERE USER_ID = ?");
            ps.setLong(1, existingUserId.longValue());
            ps.executeUpdate();
        } finally {
            DBConnection.closeQuietly(ps);
        }
    }

    private boolean hasLinkedProfile(Connection con, long userId, String role) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql;
            if ("FACULTY".equalsIgnoreCase(role)) {
                sql = "SELECT COUNT(*) FROM FACULTY WHERE USER_ID = ?";
            } else {
                sql = "SELECT COUNT(*) FROM STUDENTS WHERE USER_ID = ?";
            }

            ps = con.prepareStatement(sql);
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private boolean emailExists(Connection con, String email) throws Exception {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(
                "SELECT COUNT(*) FROM (" +
                "SELECT EMAIL FROM STUDENTS WHERE EMAIL IS NOT NULL " +
                "UNION ALL " +
                "SELECT EMAIL FROM FACULTY WHERE EMAIL IS NOT NULL" +
                ") WHERE UPPER(EMAIL) = UPPER(?)"
            );
            ps.setString(1, email.trim());
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
    }

    private Set<String> parseSubjects(String facultySubjects) {
        Set<String> subjects = new LinkedHashSet<String>();
        if (facultySubjects == null || facultySubjects.trim().isEmpty()) {
            return subjects;
        }

        String[] parts = facultySubjects.split(",");
        for (int i = 0; i < parts.length; i++) {
            String subject = parts[i] == null ? "" : parts[i].replaceAll("[<>\"']", "").trim();
            if (!subject.isEmpty()) {
                subjects.add(subject);
            }
        }
        return subjects;
    }

    private String normalizeSubjects(String facultySubjects) {
        Set<String> subjects = parseSubjects(facultySubjects);
        if (subjects.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (String subject : subjects) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(subject);
        }
        return builder.toString();
    }

    private long getNextValue(Connection con, String sequenceName) throws Exception {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement("SELECT " + sequenceName + ".NEXTVAL FROM DUAL");
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            throw new Exception("Sequence " + sequenceName + " did not return a value.");
        } finally {
            DBConnection.closeQuietly(rs);
            DBConnection.closeQuietly(ps);
        }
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
}
