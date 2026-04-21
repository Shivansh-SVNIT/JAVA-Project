package proffesor;
import java.util.*;
import java.sql.*;
import exceptions.MISExceptions.*;


public class ProfService implements ProfOperations  
{
	
    public static void assignGrade(String dept) {

    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
        Scanner sc=new Scanner(System.in);
        
        // Valid grade values
        Set<String> VALID_GRADES = new HashSet<>(Arrays.asList("AA","AB","BB","BC","CC","DD","FF"));
        
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            while (true) {

                System.out.print("Enter Course Code (0 to exit): ");
                String code = sc.nextLine();

                if (code.equals("0")) {
                    con.close();
                    return;
                }

                System.out.print("Enter Class Name: ");
                String className = sc.nextLine();

                try {
                    if (className == null || className.trim().isEmpty()) {
                        throw new InvalidClassNameException("Class name cannot be blank.");
                    }

                    String checkCourse = "SELECT * FROM professor_course WHERE code=? AND class_name=? AND prof_id=?";
                    PreparedStatement ps0 = con.prepareStatement(checkCourse);
                    ps0.setString(1, code);
                    ps0.setString(2, className);
                    ps0.setString(3, Professor.currentProfId);

                    if (!ps0.executeQuery().next()) {
                        throw new CourseNotAssignedException(
                            "Course '" + code + "' / class '" + className + "' is not assigned to you.");
                    }

                    String listQuery = "SELECT sc.sid, s.name, sc.grade FROM Student_Course sc " +
                                       "JOIN Students s ON sc.sid=s.sid WHERE sc.code=? ORDER BY sc.sid";
                    PreparedStatement psList = con.prepareStatement(listQuery);
                    psList.setString(1, code);
                    ResultSet rsList = psList.executeQuery();

                    boolean found = false;

                    while (rsList.next()) {
                        found = true;
                        int sid = rsList.getInt("sid");
                        String name = rsList.getString("name");

                        System.out.println("\nStudent: " + sid + " | " + name);
                        System.out.print("Enter New Grade (or press Enter to skip): ");
                        String grade = sc.nextLine();

                        if (grade.equals("")) continue;

                        if (!VALID_GRADES.contains(grade.toUpperCase())) {
                            throw new InvalidGradeException(
                                "'" + grade + "' is not a valid grade. Allowed: AA, AB, BB, BC, CC, DD, FF.");
                        }

                        String update = "UPDATE student_course SET grade=? WHERE sid=? AND code=?";
                        PreparedStatement ps2 = con.prepareStatement(update);
                        ps2.setString(1, grade.toUpperCase());
                        ps2.setInt(2, sid);
                        ps2.setString(3, code);
                        ps2.executeUpdate();

                        System.out.println("Updated");
                    }

                    if (!found) {
                        throw new NoStudentsEnrolledException(
                            "No students are enrolled in course '" + code + "' / class '" + className + "'.");
                    }

                    System.out.println("\nAll students processed");

                } catch (InvalidClassNameException e) {
                    System.out.println("[InvalidClassName] " + e.getMessage());
                } catch (CourseNotAssignedException e) {
                    System.out.println("[CourseNotAssigned] " + e.getMessage());
                } catch (InvalidGradeException e) {
                    System.out.println("[InvalidGrade] " + e.getMessage());
                } catch (NoStudentsEnrolledException e) {
                    System.out.println("[NoStudents] " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
    } 
	
	
	public static void listAssignedCourses(String dept) {
		
		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
        
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            String query = "SELECT * FROM professor_course WHERE prof_id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, Professor.currentProfId);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getString("code") + " | " +
                    rs.getString("title") + " | " +
                    rs.getString("class_name") +
                    " | Limit: " + rs.getInt("student_limit")
                );
            }

            if (!found) {
                System.out.println("No courses assigned to professor ID '" + Professor.currentProfId + "'.");
            }

            con.close();

        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
	}
	
	
	public static void changeSyllabus(String dept) {
		
		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
        Scanner sc=new Scanner(System.in);
        
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            System.out.print("Course Code: ");
            String code = sc.nextLine();

            String check = "SELECT * FROM professor_course WHERE code=? AND prof_id=?";
            PreparedStatement ps1 = con.prepareStatement(check);
            ps1.setString(1, code);
            ps1.setString(2, Professor.currentProfId);

            if (!ps1.executeQuery().next()) {
                throw new CourseNotAssignedException("Course '" + code + "' is not assigned to you.");
            }

            System.out.print("New Syllabus: ");
            String syllabus = sc.nextLine();

            if (syllabus == null || syllabus.trim().isEmpty()) {
                throw new InvalidSyllabusException("Syllabus cannot be blank.");
            }

            String update = "UPDATE courses SET syllabus=? WHERE course_code=?";
            PreparedStatement ps2 = con.prepareStatement(update);
            ps2.setString(1, syllabus);
            ps2.setString(2, code);
            ps2.executeUpdate();

            System.out.println("Syllabus updated");
            con.close();

        } catch (CourseNotAssignedException e) {
            System.out.println("[CourseNotAssigned] " + e.getMessage());
        } catch (InvalidSyllabusException e) {
            System.out.println("[InvalidSyllabus] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
	}
	
	
	public static void changeCredits(String dept) {
		
		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
        Scanner sc=new Scanner(System.in);
        
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            System.out.print("Course Code: ");
            String code = sc.nextLine();

            String check = "SELECT * FROM professor_course WHERE code=? AND prof_id=?";
            PreparedStatement ps1 = con.prepareStatement(check);
            ps1.setString(1, code);
            ps1.setString(2, Professor.currentProfId);

            if (!ps1.executeQuery().next()) {
                throw new CourseNotAssignedException("Course '" + code + "' is not assigned to you.");
            }

            System.out.print("New Credits: ");
            int credits = sc.nextInt();
            sc.nextLine();

            if (credits <= 0) {
                throw new InvalidCreditsException("Credits must be a positive number. Entered: " + credits + ".");
            }

            String update = "UPDATE courses SET credits=? WHERE course_code=?";
            PreparedStatement ps2 = con.prepareStatement(update);
            ps2.setInt(1, credits);
            ps2.setString(2, code);
            ps2.executeUpdate();

            System.out.println("Credits updated");
            con.close();

        } catch (CourseNotAssignedException e) {
            System.out.println("[CourseNotAssigned] " + e.getMessage());
        } catch (InvalidCreditsException e) {
            System.out.println("[InvalidCredits] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
	}
	
	
	public static void changeTimings(String dept) {
		
		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
        Scanner sc=new Scanner(System.in);
        
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            System.out.print("Course Code: ");
            String code = sc.nextLine();

            String check = "SELECT * FROM professor_course WHERE code=? AND prof_id=?";
            PreparedStatement ps1 = con.prepareStatement(check);
            ps1.setString(1, code);
            ps1.setString(2, Professor.currentProfId);

            if (!ps1.executeQuery().next()) {
                throw new CourseNotAssignedException("Course '" + code + "' is not assigned to you.");
            }

            System.out.print("New Timing: ");
            String timing = sc.nextLine();

            if (timing == null || timing.trim().isEmpty()) {
                throw new InvalidTimingException("Timing cannot be blank.");
            }

            String update = "UPDATE schedule SET timing=? WHERE course_code=?";
            PreparedStatement ps2 = con.prepareStatement(update);
            ps2.setString(1, timing);
            ps2.setString(2, code);
            ps2.executeUpdate();

            System.out.println("Timing updated");
            con.close();

        } catch (CourseNotAssignedException e) {
            System.out.println("[CourseNotAssigned] " + e.getMessage());
        } catch (InvalidTimingException e) {
            System.out.println("[InvalidTiming] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
	}
	
	
	public static void changePrerequisites(String dept) {
		
		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
        Scanner sc=new Scanner(System.in);
        
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            System.out.print("Course Code: ");
            String code = sc.nextLine();

            String check = "SELECT * FROM professor_course WHERE code=? AND prof_id=?";
            PreparedStatement ps1 = con.prepareStatement(check);
            ps1.setString(1, code);
            ps1.setString(2, Professor.currentProfId);

            if (!ps1.executeQuery().next()) {
                throw new CourseNotAssignedException("Course '" + code + "' is not assigned to you.");
            }

            System.out.print("New Prerequisite: ");
            String pre = sc.nextLine();

            String update = "UPDATE courses SET prerequisite=? WHERE course_code=?";
            PreparedStatement ps2 = con.prepareStatement(update);
            ps2.setString(1, pre);
            ps2.setString(2, code);
            ps2.executeUpdate();

            System.out.println("Prerequisite updated");
            con.close();

        } catch (CourseNotAssignedException e) {
            System.out.println("[CourseNotAssigned] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
	}
	
	
	public static void changeEnrollmentLimit(String dept) {
		
		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
        Scanner sc=new Scanner(System.in);
        
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            System.out.print("Course Code: ");
            String code = sc.nextLine();

            String check = "SELECT * FROM professor_course WHERE code=? AND prof_id=?";
            PreparedStatement ps1 = con.prepareStatement(check);
            ps1.setString(1, code);
            ps1.setString(2, Professor.currentProfId);

            if (!ps1.executeQuery().next()) {
                throw new CourseNotAssignedException("Course '" + code + "' is not assigned to you.");
            }

            System.out.print("New Limit: ");
            int limit = sc.nextInt();
            sc.nextLine();

            if (limit <= 0) {
                throw new InvalidEnrollmentLimitException("Enrollment limit must be a positive number. Entered: " + limit + ".");
            }

            String update = "UPDATE professor_course SET student_limit=? WHERE code=?";
            PreparedStatement ps2 = con.prepareStatement(update);
            ps2.setInt(1, limit);
            ps2.setString(2, code);
            ps2.executeUpdate();

            System.out.println("Limit updated");
            con.close();

        } catch (CourseNotAssignedException e) {
            System.out.println("[CourseNotAssigned] " + e.getMessage());
        } catch (InvalidEnrollmentLimitException e) {
            System.out.println("[InvalidLimit] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
	}
	
	
	public static void listEnrolledStudents(String dept) {

		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
        Scanner sc=new Scanner(System.in);
        
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            System.out.print("Enter Course Code: ");
            String code = sc.nextLine();

            System.out.print("Enter Class Name: ");
            String className = sc.nextLine();

            if (className == null || className.trim().isEmpty()) {
                throw new InvalidClassNameException("Class name cannot be blank.");
            }

            String check = "SELECT * FROM professor_course WHERE code=? AND class_name=? AND prof_id=?";
            PreparedStatement ps1 = con.prepareStatement(check);
            ps1.setString(1, code);
            ps1.setString(2, className);
            ps1.setString(3, Professor.currentProfId);

            if (!ps1.executeQuery().next()) {
                throw new CourseNotAssignedException(
                    "Course '" + code + "' / class '" + className + "' is not assigned to you.");
            }

            String query =
                "SELECT sc.sid, s.name, s.contact, s.cgpa, sc.grade, sc.course_regt_date " +
                "FROM student_course sc JOIN students s ON sc.sid = s.sid " +
                "WHERE sc.code = ? AND s.class_name = ?";
            PreparedStatement ps2 = con.prepareStatement(query);
            ps2.setString(1, code);
            ps2.setString(2, className);
            ResultSet rs = ps2.executeQuery();

            boolean found = false;
            System.out.println("\n--- Enrolled Students ---");

            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getInt("sid") + " | " + rs.getString("name") +
                    " | Contact: " + rs.getString("contact") +
                    " | CGPA: " + rs.getFloat("cgpa") +
                    " | Grade: " + rs.getString("grade") +
                    " | Registered: " + rs.getDate("course_regt_date")
                );
            }

            if (!found) {
                throw new NoStudentsEnrolledException(
                    "No students enrolled in course '" + code + "' / class '" + className + "'.");
            }

            con.close();

        } catch (InvalidClassNameException e) {
            System.out.println("[InvalidClassName] " + e.getMessage());
        } catch (CourseNotAssignedException e) {
            System.out.println("[CourseNotAssigned] " + e.getMessage());
        } catch (NoStudentsEnrolledException e) {
            System.out.println("[NoStudents] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
	}
	
	
	public static void viewSchedule(String dept)
	{
		
		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";

		try 
        {
		        
            Connection con = DriverManager.getConnection(url, user, pass);

		        
            String query =
		            "SELECT s.day, s.timing, s.location, s.course_code, pc.class_name " +
		            "FROM schedule s JOIN professor_course pc ON s.course_code = pc.code " +
		            "WHERE pc.prof_id=?";
		        
            PreparedStatement ps = con.prepareStatement(query);
		    ps.setString(1, Professor.currentProfId);
		    ResultSet rs = ps.executeQuery();

		    Map<String, List<String>> scheduleMap = new LinkedHashMap<>();

		    while (rs.next()) 
            {
		            String day = rs.getString("day");
		            String entry = rs.getString("course_code") +
		                "(" + rs.getString("class_name") + ")" +
		                "[" + rs.getString("timing") + " | " + rs.getString("location") + "]";

		            if (!scheduleMap.containsKey(day)) scheduleMap.put(day, new ArrayList<>());
		            scheduleMap.get(day).add(entry);
		    }

		    if (scheduleMap.isEmpty()) 
            {
		            throw new ProfessorScheduleNotFoundException(
		                "No schedule found for professor ID '" + Professor.currentProfId + "'.");
		    }

		        System.out.println("\n--- Professor Weekly Schedule ---\n");

		        for (String day : scheduleMap.keySet()) 
                {
		            System.out.print(day + "    ");
		            for (String entry : scheduleMap.get(day)) System.out.print(entry + "    ");
		            System.out.println();
		        }

		        con.close();

		    } catch (ProfessorScheduleNotFoundException e) {
		        System.out.println("[ScheduleNotFound] " + e.getMessage());
		    } 
            catch (Exception e) 
            {
		        System.out.println("[DBError] " + e.getMessage());
		    }
	}

    public static void viewFeedback(String dept, String code)
    {
        String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";

        //check feedback exists for course
        try
        {
            Connection con = DriverManager.getConnection(url, user, pass);

            String query = "SELECT feedback FROM FeedBack WHERE proffId=? AND CourseCode=?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, Professor.currentProfId);
            ps.setString(2, code);

            java.sql.ResultSet rs = ps.executeQuery();
            StringBuilder sb = null;
            while (rs.next()) 
            {
                String feedback = rs.getString("feedback");
                sb = new StringBuilder();
                sb.append("Feedback: ").append(feedback).append("\n");
                
            }

            if (sb != null) 
            {
                System.out.println(sb.toString());
            } else {
                System.out.println("No feedback found for course '" + code + "'.");
            }

            con.close();
        }
        catch (SQLException e) 
        {
            System.out.println("Error retrieving feedback: " + e.getMessage());
        }
    }
}
