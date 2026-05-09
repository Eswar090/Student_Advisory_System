import java.sql.*;
public class InspectStudentMappings {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123")) {
      String[] queries = new String[] {
        "select user_id, username, role from users where upper(role)='STUDENT' order by user_id fetch first 8 rows only",
        "select student_id, user_id, name, section, semester from students order by user_id fetch first 12 rows only",
        "select faculty_id, user_id, name, email, subjects from faculty order by faculty_id fetch first 12 rows only",
        "select id, faculty_id, course_id from faculty_courses order by id fetch first 20 rows only",
        "select course_id, course_name, department from courses order by course_id fetch first 20 rows only",
        "select enroll_id, student_id, course_id from enrollments order by enroll_id fetch first 20 rows only"
      };
      for (String sql : queries) {
        System.out.println("SQL> " + sql);
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
          ResultSetMetaData md = rs.getMetaData();
          int cols = md.getColumnCount();
          while (rs.next()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i <= cols; i++) {
              if (i > 1) sb.append(" | ");
              sb.append(md.getColumnLabel(i)).append('=').append(rs.getString(i));
            }
            System.out.println(sb.toString());
          }
        }
        System.out.println();
      }
    }
  }
}
