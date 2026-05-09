import java.sql.*;
public class QuerySampleData {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123")) {
      String[][] queries = {
        {"STUDENTS", "select * from (select STUDENT_ID, USER_ID, NAME, EMAIL, DEPARTMENT, YEAR, SECTION, SEMESTER from STUDENTS order by STUDENT_ID) where rownum <= 5"},
        {"FACULTY", "select * from (select FACULTY_ID, USER_ID, NAME, EMAIL, DEPARTMENT from FACULTY order by FACULTY_ID) where rownum <= 5"},
        {"COURSES", "select * from (select COURSE_ID, COURSE_NAME, DEPARTMENT, CREDITS from COURSES order by COURSE_ID) where rownum <= 5"},
        {"ENROLLMENTS", "select * from (select ENROLL_ID, STUDENT_ID, COURSE_ID from ENROLLMENTS order by ENROLL_ID) where rownum <= 10"},
        {"FACULTY_COURSES", "select * from (select ID, FACULTY_ID, COURSE_ID from FACULTY_COURSES order by ID) where rownum <= 10"},
        {"MARKS", "select * from (select MARK_ID, STUDENT_ID, COURSE_ID, INTERNAL, EXTERNAL, TOTAL, GRADE from MARKS order by MARK_ID) where rownum <= 10"},
        {"ATTENDANCE", "select * from (select ATTENDANCE_ID, STUDENT_ID, COURSE_ID, TOTAL_CLASSES, ATTENDED, PERCENTAGE from ATTENDANCE order by ATTENDANCE_ID) where rownum <= 10"},
        {"ADVISORY", "select * from (select ADVISORY_ID, STUDENT_ID, RISK_LEVEL, SUGGESTION, CREATED_AT from ADVISORY order by ADVISORY_ID) where rownum <= 10"}
      };
      for (String[] item : queries) {
        System.out.println("TABLE=" + item[0]);
        try (PreparedStatement ps = con.prepareStatement(item[1]); ResultSet rs = ps.executeQuery()) {
          ResultSetMetaData md = rs.getMetaData();
          int cols = md.getColumnCount();
          while (rs.next()) {
            for (int i = 1; i <= cols; i++) {
              if (i > 1) System.out.print(" | ");
              System.out.print(md.getColumnName(i) + "=" + rs.getString(i));
            }
            System.out.println();
          }
        }
      }
    }
  }
}
