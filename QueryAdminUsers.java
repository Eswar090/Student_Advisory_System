import java.sql.*;
public class QueryAdminUsers {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123");
         PreparedStatement ps = con.prepareStatement("select USER_ID, USERNAME, PASSWORD, ROLE from USERS where upper(ROLE)='ADMIN' order by USER_ID");
         ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        System.out.println("USER_ID="+rs.getString(1)+" | USERNAME="+rs.getString(2)+" | PASSWORD="+rs.getString(3)+" | ROLE="+rs.getString(4));
      }
    }
  }
}
