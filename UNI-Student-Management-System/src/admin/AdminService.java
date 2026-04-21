package admin;

import java.util.Scanner;
import frontEnd.*;
import java.sql.*;
import exceptions.MISExceptions.*;
import frontEnd.DBSetup;

public class AdminService implements AdminOperations 
{

	    public static void createCourse() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Course Code: ");
	            String code = sc.nextLine();

	            // Check for duplicate
	            String dupCheck = "SELECT course_code FROM courses WHERE course_code=?";
	            PreparedStatement psDup = con.prepareStatement(dupCheck);
	            psDup.setString(1, code);
	            if (psDup.executeQuery().next()) {
	                throw new DuplicateCourseException("Course with code '" + code + "' already exists.");
	            }

	            System.out.print("Title: ");
	            String title = sc.nextLine();

	            System.out.print("Credits: ");
	            int credits = sc.nextInt();
	            sc.nextLine();

	            if (credits <= 0) {
	                throw new InvalidCreditsException("Credits must be positive. Entered: " + credits + ".");
	            }

	            System.out.print("Prerequisite: ");
	            String pre = sc.nextLine();

	            System.out.print("Semester: ");
	            String sem = sc.nextLine();

	            System.out.print("Course Type: ");
	            String type = sc.nextLine();

	            System.out.print("Syllabus: ");
	            String syllabus = sc.nextLine();

	            String query = "INSERT INTO courses VALUES (?,?,?,?,?,?,?)";
	            PreparedStatement ps = con.prepareStatement(query);
	            ps.setString(1, code);
	            ps.setString(2, title);
	            ps.setInt(3, credits);
	            ps.setString(4, pre);
	            ps.setString(5, sem);
	            ps.setString(6, type);
	            ps.setString(7, syllabus);
	            ps.executeUpdate();

	            System.out.println("Course added");
	            con.close();

	        } catch (DuplicateCourseException e) {
	            System.out.println("[DuplicateCourse] " + e.getMessage());
	        } catch (InvalidCreditsException e) {
	            System.out.println("[InvalidCredits] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void removeCourse() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Enter Course Code: ");
	            String code = sc.nextLine();

	            // Check course exists
	            String existCheck = "SELECT course_code FROM courses WHERE course_code=?";
	            PreparedStatement psExist = con.prepareStatement(existCheck);
	            psExist.setString(1, code);
	            if (!psExist.executeQuery().next()) {
	                throw new CourseNotFoundException("Course '" + code + "' not found.");
	            }

	            // Check if students are enrolled
	            String enrollCheck = "SELECT COUNT(*) AS cnt FROM student_course WHERE code=? AND grade IS NULL";
	            PreparedStatement psEnroll = con.prepareStatement(enrollCheck);
	            psEnroll.setString(1, code);
	            ResultSet rsEnroll = psEnroll.executeQuery();
	            rsEnroll.next();
	            if (rsEnroll.getInt("cnt") > 0) {
	                throw new CourseHasEnrolledStudentsException(
	                    "Cannot remove course '" + code + "': " + rsEnroll.getInt("cnt") + " student(s) are currently enrolled.");
	            }

	            String query = "DELETE FROM courses WHERE course_code=?";
	            PreparedStatement ps = con.prepareStatement(query);
	            ps.setString(1, code);
	            ps.executeUpdate();

	            System.out.println("Course deleted");
	            con.close();

	        } catch (CourseNotFoundException e) {
	            System.out.println("[CourseNotFound] " + e.getMessage());
	        } catch (CourseHasEnrolledStudentsException e) {
	            System.out.println("[CourseHasStudents] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void editCourseDetails() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;

	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Enter Course Code: ");
	            String code = sc.nextLine();

	            String selectQuery = "SELECT * FROM courses WHERE course_code=?";
	            PreparedStatement ps1 = con.prepareStatement(selectQuery);
	            ps1.setString(1, code);
	            ResultSet rs = ps1.executeQuery();

	            if (!rs.next()) {
	                throw new CourseNotFoundException("Course '" + code + "' not found.");
	            }

	            int oldCredits = rs.getInt("credits");
	            String oldPre = rs.getString("prerequisite");
	            String oldSem = rs.getString("semester");
	            String oldType = rs.getString("course_type");
	            String oldSyllabus = rs.getString("syllabus");

	            System.out.println("Enter new values (0 to keep same)");

	            System.out.print("Credits: ");
	            int credits = sc.nextInt();
	            sc.nextLine();

	            System.out.print("Prerequisite: ");
	            String pre = sc.nextLine();

	            System.out.print("Semester: ");
	            String sem = sc.nextLine();

	            System.out.print("Course Type: ");
	            String type = sc.nextLine();

	            System.out.print("Syllabus: ");
	            String syllabus = sc.nextLine();

	            if (credits == 0) credits = oldCredits;
	            else if (credits < 0) throw new InvalidCreditsException("Credits cannot be negative.");

	            if (pre.equals("0")) pre = oldPre;
	            if (sem.equals("0")) sem = oldSem;
	            if (type.equals("0")) type = oldType;
	            if (syllabus.equals("0")) syllabus = oldSyllabus;

	            String updateQuery = "UPDATE courses SET credits=?, prerequisite=?, semester=?, course_type=?, syllabus=? WHERE course_code=?";
	            PreparedStatement ps2 = con.prepareStatement(updateQuery);
	            ps2.setInt(1, credits);
	            ps2.setString(2, pre);
	            ps2.setString(3, sem);
	            ps2.setString(4, type);
	            ps2.setString(5, syllabus);
	            ps2.setString(6, code);
	            ps2.executeUpdate();

	            System.out.println("Course updated successfully");
	            con.close();

	        } catch (CourseNotFoundException e) {
	            System.out.println("[CourseNotFound] " + e.getMessage());
	        } catch (InvalidCreditsException e) {
	            System.out.println("[InvalidCredits] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void assignProfessorToCourse() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Enter Course Code: ");
	            String code = sc.nextLine();

	            String selectQuery = "SELECT title, credits FROM courses WHERE course_code=?";
	            PreparedStatement ps1 = con.prepareStatement(selectQuery);
	            ps1.setString(1, code);
	            ResultSet rs = ps1.executeQuery();

	            if (!rs.next()) {
	                throw new CourseNotFoundException("Course '" + code + "' not found.");
	            }

	            System.out.println("Enter id of the professor to be assigned:");
	            String prof_id=sc.nextLine();

	            // Validate professor exists
	            String profCheck = "SELECT id FROM professor WHERE id=?";
	            PreparedStatement psProf = con.prepareStatement(profCheck);
	            psProf.setString(1, prof_id);
	            if (!psProf.executeQuery().next()) {
	                throw new ProfessorAssignmentException("Professor with ID '" + prof_id + "' does not exist.");
	            }

	            String title = rs.getString("title");
	            int credits = rs.getInt("credits");

	            System.out.print("Enter Class Name (A1/B1): ");
	            String className = sc.nextLine();

	            System.out.print("Enter Student Limit: ");
	            int limit = sc.nextInt();

	            if (limit <= 0) {
	                throw new InvalidStudentLimitException("Student limit must be positive. Entered: " + limit + ".");
	            }

	            String insertQuery = "INSERT INTO professor_course VALUES (?,?,?,?,?,?,?)";
	            PreparedStatement ps2 = con.prepareStatement(insertQuery);
	            ps2.setString(1, code);
	            ps2.setString(2, prof_id);
	            ps2.setString(3, title);
	            ps2.setInt(4, credits);
	            ps2.setString(5, className);
	            ps2.setInt(6, 0);
	            ps2.setInt(7, limit);
	            ps2.executeUpdate();

	            System.out.println("Course assigned successfully");
	            con.close();

	        } catch (CourseNotFoundException e) {
	            System.out.println("[CourseNotFound] " + e.getMessage());
	        } catch (ProfessorAssignmentException e) {
	            System.out.println("[ProfessorAssignment] " + e.getMessage());
	        } catch (InvalidStudentLimitException e) {
	            System.out.println("[InvalidLimit] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void retrieveStudentRecords() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);
	            String query = "SELECT * FROM students";
	            Statement stmt = con.createStatement();
	            ResultSet rs = stmt.executeQuery(query);

	            while (rs.next()) {
	                System.out.println(rs.getString("sid") + " " +
	                        rs.getString("name") + " " +
	                        rs.getFloat("cgpa"));
	            }

	            con.close();
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void editStudentDetails() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Enter Student ID: ");
	            String sid = sc.nextLine();

	            String selectQuery = "SELECT name, contact FROM students WHERE sid=?";
	            PreparedStatement ps1 = con.prepareStatement(selectQuery);
	            ps1.setString(1, sid);
	            ResultSet rs = ps1.executeQuery();

	            if (!rs.next()) {
	                throw new StudentUpdateException("Student with ID '" + sid + "' not found. Cannot update.");
	            }

	            String oldName = rs.getString("name");
	            String oldContact = rs.getString("contact");

	            System.out.println("Enter new values (0 to keep same)");
	            System.out.print("Name: ");
	            String name = sc.nextLine();
	            System.out.print("Contact: ");
	            String contact = sc.nextLine();

	            if (name.equals("0")) name = oldName;
	            if (contact.equals("0")) contact = oldContact;

	            String updateQuery = "UPDATE students SET name=?, contact=? WHERE sid=?";
	            PreparedStatement ps2 = con.prepareStatement(updateQuery);
	            ps2.setString(1, name);
	            ps2.setString(2, contact);
	            ps2.setString(3, sid);
	            ps2.executeUpdate();

	            System.out.println("Student updated successfully");
	            con.close();

	        } catch (StudentUpdateException e) {
	            System.out.println("[StudentUpdate] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void listAllComplaints() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);
	            String query = "SELECT * FROM complaint";
	            Statement stmt = con.createStatement();
	            ResultSet rs = stmt.executeQuery(query);

	            boolean found = false;
	            while (rs.next()) {
	                found = true;
	                System.out.println(rs.getInt("complaint_id") + " " +
	                        rs.getString("description") + " " +
	                        rs.getString("status"));
	            }

	            if (!found) System.out.println("No complaints found.");
	            con.close();
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void searchComplaintsByStatus() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Enter Status: ");
	            String status = sc.nextLine();

	            String query = "SELECT * FROM complaint WHERE status=?";
	            PreparedStatement ps = con.prepareStatement(query);
	            ps.setString(1, status);
	            ResultSet rs = ps.executeQuery();

	            boolean found = false;
	            while (rs.next()) {
	                found = true;
	                System.out.println(rs.getInt("complaint_id") + " " + rs.getString("description"));
	            }

	            if (!found) {
	                throw new ComplaintNotFoundException("No complaints found with status '" + status + "'.");
	            }

	            con.close();
	        } catch (ComplaintNotFoundException e) {
	            System.out.println("[ComplaintNotFound] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void searchComplaintsByDate() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Enter Date (YYYY-MM-DD): ");
	            String date = sc.nextLine();

	            String query = "SELECT * FROM complaint WHERE date=?";
	            PreparedStatement ps = con.prepareStatement(query);
	            ps.setString(1, date);
	            ResultSet rs = ps.executeQuery();

	            boolean found = false;
	            while (rs.next()) {
	                found = true;
	                System.out.println(rs.getInt("complaint_id") + " " +
	                        rs.getString("description")+" "+ rs.getDate("date"));
	            }

	            if (!found) {
	                throw new ComplaintNotFoundException("No complaints found on date '" + date + "'.");
	            }

	            con.close();
	        } catch (ComplaintNotFoundException e) {
	            System.out.println("[ComplaintNotFound] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

	    public static void closeComplaint() {

	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Enter Complaint ID: ");
	            int id = sc.nextInt();
	            sc.nextLine();

	            String selectQuery = "SELECT sid,name,description, status FROM complaint WHERE complaint_id=?";
	            PreparedStatement ps1 = con.prepareStatement(selectQuery);
	            ps1.setInt(1, id);
	            ResultSet rs = ps1.executeQuery();

	            if (!rs.next()) {
	                throw new ComplaintResolutionException("Complaint with ID " + id + " not found.");
	            }

	            String desc = rs.getString("description");
	            String status = rs.getString("status");
	            String sid=rs.getString("sid");
	            String name=rs.getString("name");

	            System.out.println("Student ID: "+ sid);
	            System.out.println("Student name: "+ name);
	            System.out.println("Complaint Description: " + desc);
	            System.out.println("Current Status: " + status);

	            if (status.equalsIgnoreCase("Resolved")) {
	                throw new ComplaintAlreadyResolvedException("Complaint ID " + id + " is already resolved.");
	            }

	            System.out.print("Enter Resolution: ");
	            String res = sc.nextLine();

	            System.out.print("Confirm resolve? (yes/no): ");
	            String confirm = sc.nextLine();

	            if (!confirm.equalsIgnoreCase("yes")) {
	                System.out.println("Operation cancelled");
	                con.close();
	                return;
	            }

	            String updateQuery = "UPDATE complaint SET status='Resolved', resolution=? WHERE complaint_id=?";
	            PreparedStatement ps2 = con.prepareStatement(updateQuery);
	            ps2.setString(1, res);
	            ps2.setInt(2, id);
	            ps2.executeUpdate();

	            System.out.println("Complaint resolved successfully");
	            con.close();

	        } catch (ComplaintResolutionException e) {
	            System.out.println("[ComplaintResolution] " + e.getMessage());
	        } catch (ComplaintAlreadyResolvedException e) {
	            System.out.println("[AlreadyResolved] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }
	    
	    public static void studentList() 
	    {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);
	            String query = "SELECT sid, name, contact,semester, cgpa FROM students";
	            Statement stmt = con.createStatement();
	            ResultSet rs = stmt.executeQuery(query);

	            System.out.println("\n--- Student List ---");

	            while (rs.next()) {
	                System.out.println(
	                    rs.getString("sid") + " | " + rs.getString("name") + " | " +
	                    rs.getString("contact") +" | "+ rs.getString("semester") +
	                    " | CGPA: " + rs.getFloat("cgpa")
	                );
	            }

	            con.close();
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }
	    
	    public static void profList() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);
	            String query = "SELECT id, name, contact, age, email, expertise FROM professor";
	            Statement stmt = con.createStatement();
	            ResultSet rs = stmt.executeQuery(query);

	            System.out.println("\n--- Professor List ---");

	            while (rs.next()) {
	                System.out.println(
	                    rs.getString("id") + " | " + rs.getString("name") + " | " +
	                    rs.getString("contact") + " | " + rs.getInt("age") + " | " +
	                    rs.getString("email") + " | " + rs.getString("expertise")
	                );
	            }

	            con.close();
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }
	    
	    public static void EditProfdetails()
	    {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;

	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("Enter Professor ID: ");
	            String id = sc.nextLine();

	            String selectQuery = "SELECT name, contact FROM professor WHERE id=?";
	            PreparedStatement ps1 = con.prepareStatement(selectQuery);
	            ps1.setString(1, id);
	            ResultSet rs = ps1.executeQuery();

	            if (!rs.next()) {
	                throw new ProfessorUpdateException("Professor with ID '" + id + "' not found. Cannot update.");
	            }

	            String oldName = rs.getString("name");
	            String oldContact = rs.getString("contact");

	            System.out.println("Current Name: " + oldName);
	            System.out.println("Current Contact: " + oldContact);
	            System.out.println("Enter new values (0 to keep same)");

	            System.out.print("Name: ");
	            String name = sc.nextLine();
	            System.out.print("Contact: ");
	            String contact = sc.nextLine();

	            if (name.equals("0")) name = oldName;
	            if (contact.equals("0")) contact = oldContact;

	            String updateQuery = "UPDATE professor SET name=?, contact=? WHERE id=?";
	            PreparedStatement ps2 = con.prepareStatement(updateQuery);
	            ps2.setString(1, name);
	            ps2.setString(2, contact);
	            ps2.setString(3, id);
	            ps2.executeUpdate();

	            System.out.println("Professor updated successfully");
	            con.close();

	        } catch (ProfessorUpdateException e) {
	            System.out.println("[ProfessorUpdate] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }
	    
	    public static void addStudent() {
	    	Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("SID: ");
	            String sid = sc.nextLine();

	            // Duplicate check
	            String dupCheck = "SELECT sid FROM students WHERE sid=?";
	            PreparedStatement psDup = con.prepareStatement(dupCheck);
	            psDup.setString(1, sid);
	            if (psDup.executeQuery().next()) {
	                throw new DuplicateStudentException("Student with SID '" + sid + "' already exists.");
	            }

	            System.out.print("Name: ");
	            String name = sc.nextLine();
	            System.out.print("Contact: ");
	            String contact = sc.nextLine();
	            System.out.print("Email: ");
	            String email = sc.nextLine();
	            System.out.print("Password: ");
	            String password = sc.nextLine();
	            System.out.print("Class Name: ");
	            String className = sc.nextLine();
	            System.out.print("Semester: ");
	            int sem = sc.nextInt();

	            String query = "INSERT INTO students VALUES (?,?,?,?,?,?,?,?,?,?,?)";
	            PreparedStatement ps = con.prepareStatement(query);
	            ps.setString(1, sid);
	            ps.setString(2, name);
	            ps.setString(3, contact);
	            ps.setString(4, email);
	            ps.setString(5, password);
	            ps.setString(6, className);
	            ps.setInt(7, sem);
	            ps.setInt(8, 0);
	            ps.setInt(9, 0);
	            ps.setFloat(10, 0);
	            ps.setFloat(11, 0);
	            ps.executeUpdate();

	            System.out.println("Student added successfully");
	            con.close();

	        } catch (DuplicateStudentException e) {
	            System.out.println("[DuplicateStudent] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }

		public static void addProffesor() {
			Scanner sc = new Scanner(System.in);
		    String user = "root";
		    String pass = "root";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;
	        try {
	            Connection con = DriverManager.getConnection(url, user, pass);

	            System.out.print("ID: ");
	            String id = sc.nextLine();

	            // Duplicate check
	            String dupCheck = "SELECT id FROM professor WHERE id=?";
	            PreparedStatement psDup = con.prepareStatement(dupCheck);
	            psDup.setString(1, id);
	            if (psDup.executeQuery().next()) {
	                throw new DuplicateProfessorException("Professor with ID '" + id + "' already exists.");
	            }

	            System.out.print("Name: ");
	            String name = sc.nextLine();
	            System.out.print("Contact: ");
	            String contact = sc.nextLine();
	            System.out.print("Email: ");
	            String email = sc.nextLine();
	            System.out.print("Password: ");
	            String password = sc.nextLine();
	            System.out.print("Age: ");
	            int age = sc.nextInt();
	            System.out.print("Office Hours Start: ");
	            int start = sc.nextInt();
	            System.out.print("Office Hours End: ");
	            int end = sc.nextInt();
	            System.out.print("Expertise: ");
	            String exp = sc.nextLine();

	            String query = "INSERT INTO professor VALUES (?,?,?,?,?,?,?,?,?)";
	            PreparedStatement ps = con.prepareStatement(query);
	            ps.setString(1, id);
	            ps.setString(2, name);
	            ps.setString(3, contact);
	            ps.setString(4, email);
	            ps.setString(5, password);
	            ps.setInt(6, age);
	            ps.setInt(7, start);
	            ps.setInt(8, end);
	            ps.setString(9, exp);
	            ps.executeUpdate();

	            System.out.println("Professor added successfully");
	            con.close();

	        } catch (DuplicateProfessorException e) {
	            System.out.println("[DuplicateProfessor] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }
			
	    public static void addSchedule() {

	        Scanner sc = new Scanner(System.in);
	        System.out.print("Enter Department: ");
	        String dept = sc.nextLine();
	        String url = "jdbc:mysql://localhost:3306/" + dept;
	        String user = "root";
	        String password = "root";
	        System.out.print("Enter Class Name: ");
	        String className = sc.nextLine();
	        
	        try {
	            Connection con = DriverManager.getConnection(url, user, password);
	            String query = "INSERT INTO schedule (class_name, timing, location, prof_name, day, course_code, semester) VALUES (?, ?, ?, ?, ?, ?, ?)";
	            PreparedStatement ps = con.prepareStatement(query);
	            
	            char choice;
	            
	            do {
	            	System.out.print("Enter Timing: ");
	            	String timing = sc.nextLine();

	            	if (timing == null || timing.trim().isEmpty()) {
	                    throw new InvalidScheduleException("Timing cannot be blank.");
	                }

	            	System.out.print("Enter Location: ");
	            	String location = sc.nextLine();

	            	System.out.print("Enter Professor Name: ");
	            	String profName = sc.nextLine();

	            	System.out.print("Enter Day: ");
	            	String day = sc.nextLine();

	            	System.out.print("Enter Course Code: ");
	            	String courseCode = sc.nextLine();

	            	if (courseCode == null || courseCode.trim().isEmpty()) {
	                    throw new InvalidScheduleException("Course code cannot be blank for a schedule entry.");
	                }

	            	System.out.print("Enter Semester: ");
	            	int semester = sc.nextInt();
	            	sc.nextLine();
	            	
	                ps.setString(1, className);
	                ps.setString(2, timing);
	                ps.setString(3, location);
	                ps.setString(4, profName);
	                ps.setString(5, day);
	                ps.setString(6, courseCode);
	                ps.setInt(7, semester);
	                ps.executeUpdate();
	                System.out.println("Slot added!");

	                System.out.print("Add another slot? (y/n): ");
	                choice = sc.next().charAt(0);
	                sc.nextLine();

	            } while (choice == 'y' || choice == 'Y');
	            
	            System.out.println("Schedule added successfully!");
	            ps.close();
	            con.close();

	        } catch (InvalidScheduleException e) {
	            System.out.println("[InvalidSchedule] " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("[DBError] " + e.getMessage());
	        }
	    }
	    
	    
	    public static void makeTA() {
	    	
	    	Scanner sc = new Scanner(System.in);

		    String user = "root";
		    String pass = "mayank09";
	    	System.out.println("Enter department : ");
	    	String dept=sc.nextLine();
	    	String url = "jdbc:mysql://localhost:3306/"+dept;



	        try {
	            System.out.print("Enter Student ID to make TA: ");
	            String sid = sc.nextLine();

	            Connection con = DriverManager.getConnection(url, user, pass);

	            String query = "UPDATE Students SET is_ta=TRUE WHERE sid=?";
	            PreparedStatement ps = con.prepareStatement(query);

	            ps.setString(1, sid);

	            int rows = ps.executeUpdate();

	            if (rows > 0) {
	                System.out.println("Student promoted to TA");
	            } else {
	                System.out.println("Student not found");
	            }

	            con.close();

	        } catch (Exception e) {
	            System.out.println(e.getMessage());
	        }
	}

	   public static void addBranch()
	   {
			Scanner sc = new Scanner(System.in);
			
			System.out.println("Enter new branch name: ");
			String branchName = sc.nextLine().trim();
			System.out.println("Enter branch abbreviation: ");
			String branchAbv = sc.nextLine().trim();

			DBSetup.CreateDepartmentDB(branchAbv, branchName);
	   }

	   public static void addAdmin()
	   {
			Scanner sc = new Scanner(System.in);
			System.out.println("Enter new admin email: ");
			String email = sc.nextLine().trim();
			System.out.println("Enter new admin password: ");
			String password = sc.nextLine().trim();
			DBSetup.CreateAdminDB(); 

			String url = "jdbc:mysql://localhost:3306/admindb";
			String user = "root";
			String pass = "root";

			try
			{
				Connection con = DriverManager.getConnection(url, user, pass);
				String query = "INSERT INTO admin (email, password) VALUES (?, ?)";
				PreparedStatement ps = con.prepareStatement(query);
				ps.setString(1, email);
				ps.setString(2, password);
				ps.executeUpdate();
				System.out.println("Admin added successfully");
				con.close();
			}
			catch(SQLException e)
			{
				System.out.println(e.getMessage());
			}
	   }


}