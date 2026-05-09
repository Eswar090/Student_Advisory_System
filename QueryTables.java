import java.sql.*;
public class QueryTables {
  public static void main(String[] args) throws Exception {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    try (Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "oracle123");
         PreparedStatement ps = con.prepareStatement("select table_name from user_tables order by table_name");
         ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        System.out.println(rs.getString(1));
      }
    }
  }
}
