package student;
import java.util.*;

import proffesor.Professor;
import exceptions.MISExceptions.*;

import java.sql.*;
import java.sql.Date;
import java.util.Random;


public class StudentService implements StOperations {

	public static void viewAvailableCourses(String dept) {
		
		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		Scanner sc=new Scanner(System.in);
		 try {
		        Connection con = DriverManager.getConnection(url, user, pass);

		        String sid = Student.currentStudentId;

		        String semQuery = "SELECT semester FROM students WHERE sid=?";
		        PreparedStatement ps1 = con.prepareStatement(semQuery);
		        ps1.setString(1, sid);
		        ResultSet rs1 = ps1.executeQuery();

		        if (!rs1.next()) {
		            throw new StudentNotFoundException("Student with ID '" + sid + "' not found.");
		        }

		        int sem = rs1.getInt("semester");

		        String query = "SELECT * FROM courses WHERE semester=?";
		        PreparedStatement ps2 = con.prepareStatement(query);
		        ps2.setInt(1, sem);
		        ResultSet rs = ps2.executeQuery();

		        boolean found = false;
		        System.out.println("\n--- Available courses (Semester " + sem + ") ---");

		        while (rs.next()) {
		            found = true;
		            System.out.println("\n--------------------------------------");
		            System.out.println("Course Code: " + rs.getString("course_code"));
		            System.out.println("Title: " + rs.getString("title"));
		            System.out.println("Credits: " + rs.getInt("credits"));
		            System.out.println("Prerequisite: " + rs.getString("prerequisite"));
		            System.out.println("Semester: " + rs.getString("semester"));
		            System.out.println("Course Type: " + rs.getString("course_type"));
		            System.out.println("Syllabus: " + rs.getString("syllabus"));
		        }

		        if (!found) {
		            System.out.println("No courses available for your semester");
		        }

		        System.out.println("\n--------------------------------------");
		        con.close();

		    } catch (StudentNotFoundException e) {
		        System.out.println("[StudentNotFound] " + e.getMessage());
		    } catch (Exception e) {
		        System.out.println("[DBError] " + e.getMessage());
		    }
	}

	public static void registerCourse(String dept) {

		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		Scanner sc=new Scanner(System.in);
		
		try {
	        Connection con = DriverManager.getConnection(url, user, pass);
	        String sid = Student.currentStudentId;

	        String semQuery = "SELECT semester, sem_credit FROM students WHERE sid=?";
	        PreparedStatement ps0 = con.prepareStatement(semQuery);
	        ps0.setString(1, sid);
	        ResultSet rs0 = ps0.executeQuery();

	        if (!rs0.next()) {
	            throw new StudentNotFoundException("Student with ID '" + sid + "' not found.");
	        }

	        int currentSem = rs0.getInt("semester");
	        int semCredit = rs0.getInt("sem_credit");

	        String gradeCheck = "SELECT * FROM student_course WHERE sid=? AND grade IS NULL";
	        PreparedStatement ps1 = con.prepareStatement(gradeCheck);
	        ps1.setString(1, sid);
	        ResultSet rs1 = ps1.executeQuery();

	        if (!rs1.next()) {
	            String promote = "UPDATE students SET semester=semester+1, total_credit = total_credit + sem_credit, sem_credit=0 WHERE sid=?";
	            PreparedStatement psPromote = con.prepareStatement(promote);
	            psPromote.setString(1, sid);
	            psPromote.executeUpdate();
	            currentSem++;
	            semCredit = 0;
	            System.out.println("Promoted to Semester: " + currentSem);
	        }

	        while (true) {

	            System.out.println("\n--- Available courses ---");
	            String courseQuery = "SELECT * FROM courses WHERE semester=?";
	            PreparedStatement ps2 = con.prepareStatement(courseQuery);
	            ps2.setInt(1, currentSem);
	            ResultSet rs = ps2.executeQuery();

	            while (rs.next()) {
	                System.out.println(
	                    rs.getString("course_code") + " | " +
	                    rs.getString("title") + " | " +
	                    rs.getInt("credits") + " | " +
	                    rs.getString("course_type")
	                );
	            }

	            System.out.print("\nEnter Course Code (0 to stop): ");
	            String code = sc.nextLine();
	            if (code.equals("0")) break;

	            try {
	                // Validate course exists
	                String checkCourse = "SELECT * FROM courses WHERE course_code=?";
	                PreparedStatement ps3 = con.prepareStatement(checkCourse);
	                ps3.setString(1, code);
	                ResultSet rs3 = ps3.executeQuery();

	                if (!rs3.next()) {
	                    throw new InvalidCourseException("Course code '" + code + "' does not exist.");
	                }

	                int credits = rs3.getInt("credits");
	                String pre = rs3.getString("prerequisite");
	                String type = rs3.getString("course_type");

	                // Already enrolled check
	                String enrollCheck = "SELECT * FROM student_course WHERE sid=? AND code=? AND grade IS NULL";
	                PreparedStatement psEnroll = con.prepareStatement(enrollCheck);
	                psEnroll.setString(1, sid);
	                psEnroll.setString(2, code);
	                if (psEnroll.executeQuery().next()) {
	                    throw new AlreadyEnrolledException("You are already enrolled in course '" + code + "'.");
	                }

	                // Course full check
	                String limitQuery = "SELECT student_limit, enrolled_count FROM professor_course WHERE code=?";
	                PreparedStatement psLimit = con.prepareStatement(limitQuery);
	                psLimit.setString(1, code);
	                ResultSet rsLimit = psLimit.executeQuery();
	                if (rsLimit.next()) {
	                    int limit = rsLimit.getInt("student_limit");
	                    int enrolled = rsLimit.getInt("enrolled_count");
	                    if (enrolled >= limit) {
	                        throw new CourseFullException("Course '" + code + "' is full (" + enrolled + "/" + limit + " seats taken).");
	                    }
	                }

	                // Credit limit check
	                if (semCredit + credits > 20) {
	                    throw new CreditLimitExceededException(
	                        "Adding " + credits + " credits would exceed the 20-credit semester limit. Current: " + semCredit + ".");
	                }

	                // Elective: core-first rule
	                if (type.equalsIgnoreCase("Elective")) {
	                    String coreCheck =
	                        "SELECT * FROM courses c WHERE c.semester=? AND c.course_type='Core' " +
	                        "AND c.course_code NOT IN (SELECT code FROM student_course WHERE sid=?)";
	                    PreparedStatement psCore = con.prepareStatement(coreCheck);
	                    psCore.setInt(1, currentSem);
	                    psCore.setString(2, sid);
	                    if (psCore.executeQuery().next()) {
	                        throw new CoreCoursesNotCompletedException(
	                            "You must register all Core courses before registering elective '" + code + "'.");
	                    }
	                }

	                // Prerequisite check
	                if (pre != null && !pre.equals("")) {
	                    String checkPre = "SELECT * FROM student_course WHERE sid=? AND code=? AND grade IS NOT NULL";
	                    PreparedStatement ps5 = con.prepareStatement(checkPre);
	                    ps5.setString(1, sid);
	                    ps5.setString(2, pre);
	                    if (!ps5.executeQuery().next()) {
	                        throw new PrerequisiteNotMetException("Prerequisite course '" + pre + "' has not been completed.");
	                    }
	                }

	                // Insert registration
	                String insert =
	                    "INSERT INTO student_course (code, title, sid, credits, professor_name, course_regt_date, drop_deadline, grade) " +
	                    "VALUES (?, ?, ?, ?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 1 MONTH), NULL)";
	                PreparedStatement ps6 = con.prepareStatement(insert);
	                ps6.setString(1, code);
	                ps6.setString(2, rs3.getString("title"));
	                ps6.setString(3, sid);
	                ps6.setInt(4, credits);
	                ps6.setString(5, "");
	                ps6.executeUpdate();

	                String updateCredit = "UPDATE students SET sem_credit = sem_credit + ? WHERE sid=?";
	                PreparedStatement ps7 = con.prepareStatement(updateCredit);
	                ps7.setInt(1, credits);
	                ps7.setString(2, sid);
	                ps7.executeUpdate();

	                semCredit += credits;
	                System.out.println("Course Registered Successfully");

	            } catch (InvalidCourseException e) {
	                System.out.println("[InvalidCourse] " + e.getMessage());
	            } catch (AlreadyEnrolledException e) {
	                System.out.println("[AlreadyEnrolled] " + e.getMessage());
	            } catch (CourseFullException e) {
	                System.out.println("[CourseFull] " + e.getMessage());
	            } catch (CreditLimitExceededException e) {
	                System.out.println("[CreditLimit] " + e.getMessage());
	            } catch (CoreCoursesNotCompletedException e) {
	                System.out.println("[CoreFirst] " + e.getMessage());
	            } catch (PrerequisiteNotMetException e) {
	                System.out.println("[Prerequisite] " + e.getMessage());
	            }
	        }

	        con.close();

	    } catch (StudentNotFoundException e) {
	        System.out.println("[StudentNotFound] " + e.getMessage());
	    } catch (Exception e) {
	        System.out.println("[DBError] " + e.getMessage());
	    }
	}

	public static void dropCourse(String dept)  {

		String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		Scanner sc=new Scanner(System.in);

		    try {
		        Connection con = DriverManager.getConnection(url, user, pass);
		        String sid = Student.currentStudentId;

		        System.out.print("Enter Course Code: ");
		        String code = sc.nextLine();

		        String check = "SELECT credits, drop_deadline FROM student_course WHERE sid=? AND code=?";
		        PreparedStatement ps1 = con.prepareStatement(check);
		        ps1.setString(1, sid);
		        ps1.setString(2, code);
		        ResultSet rs = ps1.executeQuery();

		        if (!rs.next()) {
		            throw new CourseNotRegisteredException("You are not registered in course '" + code + "'.");
		        }
		        
		        Date deadline = rs.getDate("drop_deadline");
		        Date today = new Date(System.currentTimeMillis());

		        if (today.after(deadline)) {
		            throw new DropDeadlinePassedException(
		                "Drop deadline for course '" + code + "' was " + deadline + ". Cannot drop after deadline.");
		        }

		        int credits = rs.getInt("credits");

		        String delete = "DELETE FROM student_course WHERE sid=? AND code=?";
		        PreparedStatement ps2 = con.prepareStatement(delete);
		        ps2.setString(1, sid);
		        ps2.setString(2, code);
		        ps2.executeUpdate();

		        String updateCredit = "UPDATE students SET sem_credit = sem_credit - ? WHERE sid=?";
		        PreparedStatement ps3 = con.prepareStatement(updateCredit);
		        ps3.setInt(1, credits);
		        ps3.setString(2, sid);
		        ps3.executeUpdate();

		        System.out.println("Course dropped successfully");
		        con.close();

		    } catch (CourseNotRegisteredException e) {
		        System.out.println("[CourseNotRegistered] " + e.getMessage());
		    } catch (DropDeadlinePassedException e) {
		        System.out.println("[DropDeadline] " + e.getMessage());
		    } catch (Exception e) {
		        System.out.println("[DBError] " + e.getMessage());
		    }
		
	}

    public static void viewSchedule(String dept) {
    	
    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";

		    try {
		        Connection con = DriverManager.getConnection(url, user, pass);

		        String query =
		            "SELECT s.day, s.timing, s.location, s.course_code, s.prof_name " +
		            "FROM schedule s " +
		            "JOIN student_course sc ON s.course_code = sc.code " +
		            "WHERE sc.sid=?";
		        PreparedStatement ps = con.prepareStatement(query);
		        ps.setString(1, Student.currentStudentId);
		        ResultSet rs = ps.executeQuery();

		        Map<String, List<String[]>> scheduleMap = new HashMap<>();

		        while (rs.next()) {
		            String day = rs.getString("day");
		            String timing = rs.getString("timing");
		            String entry = rs.getString("course_code") +
		                "[" + timing + " | " + rs.getString("location") + " | " + rs.getString("prof_name") + "]";
		            scheduleMap.computeIfAbsent(day, k -> new ArrayList<>()).add(new String[]{timing, entry});
		        }

		        if (scheduleMap.isEmpty()) {
		            throw new ScheduleNotFoundException("No schedule found for student ID '" + Student.currentStudentId + "'.");
		        }

		        List<String> days = Arrays.asList("Monday", "Tuesday", "Wednesday", "Thursday", "Friday");
		        System.out.println("\n--- Weekly Schedule ---\n");

		        for (String day : days) {
		            System.out.print(day + "    ");
		            List<String[]> courses = scheduleMap.get(day);
		            if (courses != null) {
		                courses.sort((a, b) -> Double.compare(
		                    Double.parseDouble(a[0].split(" - ")[0]),
		                    Double.parseDouble(b[0].split(" - ")[0])
		                ));
		                for (String[] c : courses) System.out.print(c[1] + "    ");
		            }
		            System.out.println();
		        }
		        con.close();

		    } catch (ScheduleNotFoundException e) {
		        System.out.println("[ScheduleNotFound] " + e.getMessage());
		    } catch (Exception e) {
		        System.out.println("[DBError] " + e.getMessage());
		    }
		}
    

    public static void trackAcademicProgress(String dept) {

    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		
		try {
	        Connection con = DriverManager.getConnection(url, user, pass);
	        String sid = Student.currentStudentId;

	        String semQuery = "SELECT semester, sgpa, cgpa FROM students WHERE sid=?";
	        PreparedStatement ps0 = con.prepareStatement(semQuery);
	        ps0.setString(1, sid);
	        ResultSet rs0 = ps0.executeQuery();

	        if (!rs0.next()) {
	            throw new StudentNotFoundException("Student with ID '" + sid + "' not found.");
	        }

	        int currentSem = rs0.getInt("semester");
	        System.out.println("Previous SGPA: " + rs0.getFloat("sgpa"));
	        System.out.println("Previous CGPA: " + rs0.getFloat("cgpa"));

	        String check =
	            "SELECT * FROM student_course sc JOIN courses c ON sc.code = c.course_code " +
	            "WHERE sc.sid=? AND c.semester=? AND sc.grade IS NULL";
	        PreparedStatement ps1 = con.prepareStatement(check);
	        ps1.setString(1, sid);
	        ps1.setInt(2, currentSem);

	        if (ps1.executeQuery().next()) {
	            throw new GradesIncompleteException("Grades for semester " + currentSem + " are not fully assigned yet.");
	        }

	        String semQueryCourses =
	            "SELECT sc.credits, sc.grade FROM student_course sc " +
	            "JOIN courses c ON sc.code = c.course_code WHERE sc.sid=? AND c.semester=?";
	        PreparedStatement ps2 = con.prepareStatement(semQueryCourses);
	        ps2.setString(1, sid);
	        ps2.setInt(2, currentSem);
	        ResultSet rs2 = ps2.executeQuery();

	        double semPoints = 0;
	        int semCredits = 0;
	        boolean fail = false;

	        while (rs2.next()) {
	            String grade = rs2.getString("grade");
	            int credits = rs2.getInt("credits");
	            int gp = getGradePoint(grade);
	            if (grade.equals("FF")) fail = true;
	            else semCredits += credits;
	            semPoints += gp * credits;
	        }

	        if (semCredits == 0) {
	            throw new NoValidCreditsException("No valid credits found (all FF). SGPA cannot be calculated.");
	        }

	        double sgpa = semPoints / semCredits;

	        String allQuery = "SELECT credits, grade FROM student_course WHERE sid=?";
	        PreparedStatement ps3 = con.prepareStatement(allQuery);
	        ps3.setString(1, sid);
	        ResultSet rs3 = ps3.executeQuery();

	        double totalPoints = 0;
	        int totalCredits = 0;

	        while (rs3.next()) {
	            String grade = rs3.getString("grade");
	            int credits = rs3.getInt("credits");
	            if (!grade.equals("FF")) {
	                totalCredits += credits;
	                totalPoints += getGradePoint(grade) * credits;
	            }
	        }

	        double cgpa = totalPoints / totalCredits;

	        System.out.println("\nSGPA (Current Semester): " + sgpa);
	        System.out.println("CGPA (Overall): " + cgpa);
	        if (fail) System.out.println("You have failed in one or more subjects (FF)");

	        String update = "UPDATE students SET sgpa=?, cgpa=? WHERE sid=?";
	        PreparedStatement ps4 = con.prepareStatement(update);
	        ps4.setDouble(1, sgpa);
	        ps4.setDouble(2, cgpa);
	        ps4.setString(3, sid);
	        ps4.executeUpdate();

	        System.out.println("Academic progress updated successfully");
	        con.close();

	    } catch (StudentNotFoundException e) {
	        System.out.println("[StudentNotFound] " + e.getMessage());
	    } catch (GradesIncompleteException e) {
	        System.out.println("[GradesIncomplete] " + e.getMessage());
	    } catch (NoValidCreditsException e) {
	        System.out.println("[NoValidCredits] " + e.getMessage());
	    } catch (Exception e) {
	        System.out.println("[DBError] " + e.getMessage());
	    }
    }
    
    public static int getGradePoint(String grade) {
        if (grade == null) return 0;
        switch (grade) {
            case "AA": return 10; case "AB": return 9; case "BB": return 8;
            case "BC": return 7; case "CC": return 6; case "DD": return 5;
            case "FF": return 0; default: return 0;
        }
    }

    public static void viewRegisteredCourses(String dept) {
    	
    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";

        try {
            Connection con = DriverManager.getConnection(url, user, pass);
            String query = "SELECT code, title, credits, grade, course_regt_date FROM student_course WHERE sid=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, Student.currentStudentId);
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            System.out.println("\n--- Registered courses ---");

            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getString("code") + " | " + rs.getString("title") +
                    " | Credits: " + rs.getInt("credits") +
                    " | Grade: " + rs.getString("grade") +
                    " | Registered: " + rs.getDate("course_regt_date")
                );
            }

            if (!found) System.out.println("No courses registered");
            con.close();

        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
    }

    public static void submitComplaint(String dept) {
    	
    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		Scanner sc=new Scanner(System.in);
		Random ran=new Random();
		int num=ran.nextInt(90000)+10000;

        try {
            Connection con = DriverManager.getConnection(url, user, pass);
            System.out.print("Enter complaint name: ");
            String name = sc.nextLine();
            System.out.print("Describe complaint: ");
            String desc = sc.nextLine();

            if (name == null || name.trim().isEmpty()) {
                throw new InvalidComplaintException("Complaint name cannot be blank.");
            }
            if (desc == null || desc.trim().isEmpty()) {
                throw new InvalidComplaintException("Complaint description cannot be blank.");
            }

            String query = "INSERT INTO complaint VALUES ('"+num+"', ?, ?, ?,CURDATE(), 'Pending', NULL)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, Student.currentStudentId);
            ps.setString(2, name);
            ps.setString(3, desc);
            ps.executeUpdate();

            System.out.println("Complaint submitted");
            con.close();

        } catch (InvalidComplaintException e) {
            System.out.println("[InvalidComplaint] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
    }

    public static void viewComplaints(String dept) {

    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		Scanner sc=new Scanner(System.in);
		
        try {
            Connection con = DriverManager.getConnection(url, user, pass);
            System.out.print("Enter complaint name: ");
            String cname= sc.nextLine();

            String query = "SELECT * FROM complaint WHERE TRIM(name)=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1,cname.trim());
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getInt("complaint_id") + " | " +
                    rs.getString("description") + " | " +
                    rs.getString("status")
                );
            }

            if (!found) {
                throw new ComplaintNotFoundException("No complaint found with name '" + cname + "'.");
            }

            con.close();

        } catch (ComplaintNotFoundException e) {
            System.out.println("[ComplaintNotFound] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
    }
    
    public static void checkCreditLoad(String dept) {

    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		
        try {
            Connection con = DriverManager.getConnection(url, user, pass);
            String query = "SELECT SUM(credits) FROM student_course WHERE sid=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, Student.currentStudentId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            int total = rs.getInt(1);

            System.out.println("Total Registered Credits: " + total);

            if (total > 20) {
                throw new CreditLimitExceededException("Credit overload: " + total + " credits registered (max 20).");
            } else if (total == 20) {
                System.out.println("Maximum credit limit reached");
            } else {
                System.out.println("You can register more courses");
            }

            con.close();

        } catch (CreditLimitExceededException e) {
            System.out.println("[CreditLimit] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
    }
    
    public static void viewCompletedCourses(String dept) {

    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		
        try {
            Connection con = DriverManager.getConnection(url, user, pass);
            String query = "SELECT code, title, credits, grade FROM student_course WHERE sid=? AND grade IS NOT NULL";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, Student.currentStudentId);
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            System.out.println("\n--- Completed courses ---");

            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getString("code") + " | " + rs.getString("title") +
                    " | Credits: " + rs.getInt("credits") +
                    " | Grade: " + rs.getString("grade")
                );
            }

            if (!found) System.out.println("No completed courses yet");
            con.close();

        } catch (Exception e) {
            System.out.println("[DBError] " + e.getMessage());
        }
    }


	

	public static void submitFeedback(String branch)
	{
		//show current courses 
		//and also they got grade or not
		//then ask for which course they want to give feedback

		//calling show all couces;
		viewRegisteredCourses(branch);

		System.out.println("Cources that completed and got grade");
		Scanner sc=new Scanner(System.in);
		System.out.println("U can give feedback only for the courses which are completed and got grade");

		while(true)
		{
			System.out.println("Enter course code for which u want to give feedback or 0 to exit");
			String CourseCode=sc.nextLine();
			if(CourseCode.equals("0"))
				break;
			else
			{
				//check that course is completed or not
				String url = "jdbc:mysql://localhost:3306/"+branch;
				String user = "root";
				String pass ="root";

				try 
				{
					Connection con = DriverManager.getConnection(url, user, pass);

					String check = "SELECT * FROM student_course WHERE sid=? AND code=?";
					PreparedStatement ps1 = con.prepareStatement(check);
					ps1.setString(1, Student.currentStudentId);
					ps1.setString(2, CourseCode);

					ResultSet rs = ps1.executeQuery();

					if (!rs.next()) 
					{
						System.out.println("You are not registered in course '" + CourseCode + "'.");
						continue;
					}
					else if(rs.getString("grade")==null)
					{
						System.out.println("Grades for this course is not assigned yet. Feedback cannot be submitted.");
						continue;
					}
					else
					{
						System.out.println("Enter your feedback for course "+CourseCode);
						String feedback=sc.nextLine();

						String proffId=rs.getString("professor_name");
						String SID=Student.currentStudentId;

						String query = "INSERT INTO FeedBack (proffId, SID, CourseCode, feedback) VALUES (?, ?, ?, ?)";
						PreparedStatement ps = con.prepareStatement(query);
						ps.setString(1, proffId);
						ps.setString(2, SID);
						ps.setString(3, CourseCode);
						ps.setString(4, feedback.toString());
						ps.executeUpdate();
						System.out.println("Feedback submitted successfully");
						con.close();

					}
				}

				catch (SQLException e) 
				{
					System.out.println(e.getMessage());
				}

			}
		}






	}
	
}
