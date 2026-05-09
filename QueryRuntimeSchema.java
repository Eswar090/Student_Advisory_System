import java.sql.*;
public class QueryRuntimeSchema {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123")) {
      String[] tables = {"COURSES","ENROLLMENTS","FACULTY_COURSES","ADVISORY","NOTIFICATIONS","STUDENT_SUMMARY"};
      DatabaseMetaData md = con.getMetaData();
      for (String table : tables) {
        try (ResultSet rs = md.getColumns(null, con.getSchema(), table, null)) {
          System.out.println("TABLE=" + table);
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
