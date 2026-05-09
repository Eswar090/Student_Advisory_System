# SMARTSTUDENTSYSTEM Backend Implementation TODO

Current Working Directory: Student_Advisory (Tomcat webapp root)

## Approved Plan Summary
- Create JSP + Java DAO + Oracle backend **in current Student_Advisory/** (alongside existing Frontend/)
- No changes to Frontend/
- Files: WEB-INF structure, DAOs, JSPs, web.xml
- DB: Oracle XE localhost:1521/XE, user system/oracle123

## Step-by-Step TODO (Breakdown of Approved Plan)

### [ ] Step 1: Setup Directories & Download JDBC Driver
- Create WEB-INF/classes/, WEB-INF/lib/
- Download ojdbc8.jar to WEB-INF/lib/ (execute curl command)

### [ ] Step 2: Create Java DAO Classes (Uncompiled)
- DBConnection.java
- LoginDAO.java
- StudentDAO.java
- FacultyDAO.java
- AdminDAO.java

### [ ] Step 3: Compile Java Classes
- javac -cp "WEB-INF/lib/ojdbc8.jar" WEB-INF/classes/*.java

### [✅] Step 4: Create web.xml
- WEB-INF/web.xml with welcome-file index.jsp ✓

### [✅] Step 5: Create JSP Pages with Backend Logic
- index.jsp ✓, login.jsp ✓, logout.jsp ✓
- adminDashboard.jsp ✓, facultyDashboard.jsp ✓, facultyAddMarks.jsp ✓
- studentDashboard.jsp ✓, studentMarks.jsp ✓, studentAttendance.jsp ✓

### [✅] Step 6: Provide Database Schema SQL
- database_schema.sql created with all tables + sample data ✓

### [ ] Step 7: Test Deployment
- Restart Tomcat (if needed)
- Access http://localhost:8080/Student_Advisory/index.jsp
- Test login → dashboard flows

### [ ] Step 8: Mark Complete
- Update this TODO.md ✅
- attempt_completion

**Progress: Ready for Step 1**

**Notes:**
- All JSPs: minimal HTML + <% DAO calls %>
- Passwords plain-text per task spec
- Update this file after each major step ✓

