import java.sql.*;
public class QueryAdminSample {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123");
         PreparedStatement ps = con.prepareStatement("select a.ADMIN_ID, a.USER_ID, a.NAME, a.EMAIL, u.USERNAME, u.ROLE from ADMIN a join USERS u on u.USER_ID = a.USER_ID order by a.ADMIN_ID");
         ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        System.out.println("ADMIN_ID="+rs.getString(1)+" | USER_ID="+rs.getString(2)+" | NAME="+rs.getString(3)+" | EMAIL="+rs.getString(4)+" | USERNAME="+rs.getString(5)+" | ROLE="+rs.getString(6));
      }
    }
  }
}
