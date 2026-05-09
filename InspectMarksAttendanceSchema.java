import java.sql.*;
public class InspectMarksAttendanceSchema {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123")) {
      DatabaseMetaData md = con.getMetaData();
      String[] tables = {"MARKS", "ATTENDANCE"};
      for (String table : tables) {
        System.out.println("TABLE=" + table);
        try (ResultSet rs = md.getColumns(null, con.getSchema(), table, null)) {
          while (rs.next()) {
            System.out.println("  " + rs.getString("COLUMN_NAME") + " | " + rs.getString("TYPE_NAME"));
          }
        }
      }
    }
  }
}
