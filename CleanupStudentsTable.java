import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class CleanupStudentsTable {
    public static void main(String[] args) throws Exception {
        Class.forName("oracle.jdbc.driver.OracleDriver");
        try (Connection con = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521:xe",
                "system",
                "oracle123")) {
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM STUDENTS WHERE NAME IS NULL OR SECTION IS NULL OR SEMESTER IS NULL")) {
                int deleted = ps.executeUpdate();
                System.out.println("Deleted invalid STUDENTS rows: " + deleted);
            }
        }
    }
}
