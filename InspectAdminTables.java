import java.sql.*;
public class InspectAdminTables {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123")) {
      DatabaseMetaData md = con.getMetaData();
      String[] tables = {"ADMIN", "ADMIN_LOGS", "NOTIFICATIONS"};
      for (String table : tables) {
        System.out.println("TABLE=" + table);
        try (ResultSet rs = md.getColumns(null, con.getSchema(), table, null)) {
          while (rs.next()) {
            System.out.println("  " + rs.getString("COLUMN_NAME") + " | " + rs.getString("TYPE_NAME"));
          }
        }
        try (PreparedStatement ps = con.prepareStatement("select * from (select * from " + table + " order by 1) where rownum <= 10");
             ResultSet rs = ps.executeQuery()) {
          ResultSetMetaData rsm = rs.getMetaData();
          while (rs.next()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i <= rsm.getColumnCount(); i++) {
              if (i > 1) sb.append(" | ");
              sb.append(rsm.getColumnName(i)).append("=").append(rs.getString(i));
            }
            System.out.println(sb.toString());
          }
        } catch (Exception sampleEx) {
          System.out.println("  SAMPLE_ERROR=" + sampleEx.getMessage());
        }
      }
    }
  }
}
