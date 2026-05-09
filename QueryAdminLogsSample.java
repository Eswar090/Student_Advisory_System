import java.sql.*;
public class QueryAdminLogsSample {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123");
         PreparedStatement ps = con.prepareStatement("select * from (select LOG_ID, ADMIN_ID, ACTION, LOG_DATE from ADMIN_LOGS order by LOG_DATE desc nulls last, LOG_ID desc) where rownum <= 20");
         ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        System.out.println("LOG_ID="+rs.getString(1)+" | ADMIN_ID="+rs.getString(2)+" | ACTION="+rs.getString(3)+" | LOG_DATE="+rs.getString(4));
      }
    }
  }
}
