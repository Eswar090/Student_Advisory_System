import com.student.dao.BulkStudentImportDAO;

public class BulkInsertCse4AStudents {
    public static void main(String[] args) {
        try {
            BulkStudentImportDAO dao = new BulkStudentImportDAO();
            int count = dao.seedSemester4Cse4AStudents();
            System.out.println("Inserted/updated " + count + " students successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
