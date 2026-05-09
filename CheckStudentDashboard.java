import java.util.*;
import com.student.dao.StudentDAO;
public class CheckStudentDashboard {
  public static void main(String[] args) throws Exception {
    StudentDAO dao = new StudentDAO();
    Map<String,Object> data = dao.getStudentDashboard("STU001");
    System.out.println("name=" + data.get("name"));
    System.out.println("section=" + data.get("section"));
    System.out.println("semester=" + data.get("semester"));
    System.out.println("classStrength=" + data.get("classStrength"));
    System.out.println("coordinator=" + data.get("coordinator"));
    java.util.List list = (java.util.List) data.get("facultyList");
    System.out.println("facultyCount=" + (list == null ? -1 : list.size()));
    if (list != null) {
      for (Object item : list) {
        System.out.println(item);
      }
    }
  }
}
