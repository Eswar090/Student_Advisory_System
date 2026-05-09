import java.sql.*;
public class InspectFacultySchema {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123")) {
      String[] tables = {"USERS","STUDENTS","FACULTY","SUBJECTS","SECTIONS","FACULTY_SUBJECT_ASSIGNMENT","COURSES","FACULTY_COURSES","MARKS","ATTENDANCE"};
      DatabaseMetaData md = con.getMetaData();
      for (String table : tables) {
        System.out.println("TABLE=" + table);
        try (ResultSet rs = md.getColumns(null, con.getSchema(), table, null)) {
          boolean found = false;
          while (rs.next()) {
            found = true;
            System.out.println("  " + rs.getString("COLUMN_NAME") + " | " + rs.getString("TYPE_NAME"));
          }
          if (!found) System.out.println("  <missing>");
        }
      }
    }
  }
}
