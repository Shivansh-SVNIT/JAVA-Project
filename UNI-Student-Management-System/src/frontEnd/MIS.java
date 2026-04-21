package frontEnd;
import java.util.*;


import admin.AdminOperations;
import admin.AdminService;
import exceptions.MISExceptions.*;
import admin.Admin;
import proffesor.ProfOperations;
import proffesor.ProfService;
import proffesor.Professor;
import proffesor.TeachingAssistant;
import student.StudentService;
import student.Student;
import student.StOperations;

public class MIS {
	/*public static void main(String[] args)
	{
		DBSetup.addDept();
	}*/
	
	 
	
	

    static StudentService studentService = new StudentService();
    static ProfService professorService = new ProfService();
    static AdminService adminService = new AdminService();

    public static void main(String[] args) 
    {
    	Scanner sc=new Scanner(System.in);
    	
        while (true) {
            displayMainMenu();
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    handleLogin();
                    break;
                case 2:
                    exitApplication();
                    return;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }
    

    static void displayMainMenu() {
        System.out.println("\n===== MIS SYSTEM =====");
        System.out.println("1. Enter Application");
        System.out.println("2. Exit");
        System.out.print("Enter choice: ");
    }

    static void handleLogin() {
    	
    	Scanner sc=new Scanner(System.in);

        System.out.println("\nLogin as:");
        System.out.println("1. Student");
        System.out.println("2. Professor");
        System.out.println("3. Admin");
        System.out.println("4. Teaching Assistant");
        System.out.println("0. Exit");

        int role = sc.nextInt();
        sc.nextLine();
        
        if (role==0)
        	MIS.displayMainMenu();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        switch (role) {
            case 1:
            	System.out.println("Enter your department:");
            	String dep=sc.nextLine();       
                Student student = new Student();
                if (student.login(dep,email, password)) {
                    handleStudentMenu(dep);
                } else {
                    
                	try
                	{
                		throw new InvalidLoginException("login failed due to invalid credentials.");
                	}
                	catch(InvalidLoginException ex)
                	{
                		ex.printStackTrace();
                	}
                }
                break;

            case 2:
            	System.out.println("Enter your department:");
            	String depp=sc.nextLine();
                Professor professor = new Professor();
                if (professor.login(depp,email, password)) {
                    handleProfessorMenu(depp);
                } else {
                	
                	try
                	{
                		throw new InvalidLoginException("login failed due to invalid credentials.");
                	}
                	catch(InvalidLoginException ex)
                	{
                		ex.printStackTrace();
                	}
                    
                }
                break;

            case 3:
                Admin admin = new Admin();
                if (admin.login(email, password)) {
                    handleAdminMenu();
                } else {
                	
                	try
                	{
                		throw new InvalidLoginException("login failed due to invalid credentials.");
                	}
                	catch(InvalidLoginException ex)
                	{
                		ex.printStackTrace();
                	}
                    
                }
                break;
                
            case 4:
            	System.out.println("Enter your department:");
            	String dep1=sc.nextLine();       
                Student student1 = new Student();
                if (student1.login(dep1,email, password)) {
                    handleTAMenu(dep1);
                } else {
                    
                	try
                	{
                		throw new InvalidLoginException("login failed due to invalid credentials.");
                	}
                	catch(InvalidLoginException ex)
                	{
                		ex.printStackTrace();
                	}
                }
                break;

            default:
                System.out.println("Invalid role");
        }
    }
    
    
    static void handleTAMenu(String dept) {

        TeachingAssistant ta = new TeachingAssistant();
        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== TA MENU =====");
            System.out.println("1. Student Features");
            System.out.println("2. Assist in Grading");
            System.out.println("0. Logout");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    handleStudentMenu(dept); 
                    break;

                case 2:

                    System.out.print("Enter Course Code: ");
                    String code = sc.nextLine();

                    System.out.print("Enter Class Name: ");
                    String cls = sc.nextLine();

                    ta.assistInGrading(code, cls,dept);
                    break;

                case 0:
                    return;
            }
        }
    }


    static void handleStudentMenu(String deptmt) {
    	
    	Scanner sc=new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Student Menu =====");
            System.out.println("1. View Courses");
            System.out.println("2. Register Course");
            System.out.println("3. Drop Course");
            System.out.println("4. View Schedule");
            System.out.println("5. View SGPA/CGPA");
            System.out.println("6. Submit Complaint");
            System.out.println("7. View Complaint Status");
            System.out.println("8. Submit Feedback");
            System.out.println("9. Logout");
        
    

            int ch = sc.nextInt();

            switch (ch) {
                case 1:
                    StudentService.viewAvailableCourses(deptmt);
                    break;
                case 2:
                    StudentService.registerCourse(deptmt);
                    break;
                case 3:
                    StudentService.dropCourse(deptmt);
                    break;
                case 4:
                    StudentService.viewSchedule(deptmt);
                    break;
                case 5:
                    StudentService.trackAcademicProgress(deptmt);
                    break;
                case 6:
                    StudentService.submitComplaint(deptmt);
                    break;
                case 7:
                    StudentService.viewComplaints(deptmt);
                    break;
                case 8:
                    StudentService.submitFeedback(deptmt);
                    break;
                case 9:
                    return;
                default:
                    System.out.println("Invalid choice");
            }
        }
}
        


        
    public static void handleProfessorMenu(String dept) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== PROFESSOR MENU =====");
            System.out.println("1. View Courses");
            System.out.println("2. Course Management");
            System.out.println("3. Student Management");
            System.out.println("4. Grading");
            System.out.println("5. View Schedule");
            System.out.println("0. Logout");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    ProfService.listAssignedCourses(dept);
                    break;

                case 2:
                    while (true) {

                        System.out.println("\n--- COURSE MANAGEMENT ---");
                        System.out.println("1. Change Credits");
                        System.out.println("2. Change Syllabus");
                        System.out.println("3. Change Prerequisites");
                        System.out.println("4. Change Timings");
                        System.out.println("5. Change Enrollment Limit");
                        System.out.println("6. View Feedback");
                        System.out.println("0. Back");

                        int c = sc.nextInt();
                        sc.nextLine();

                        switch (c) {

                            case 1:
                            	ProfService.changeCredits(dept);
                                break;

                            case 2:
                            	ProfService.changeSyllabus(dept);
                                break;

                            case 3:
                            	ProfService.changePrerequisites(dept);
                                break;

                            case 4:
                            	ProfService.changeTimings(dept);
                                break;

                            case 5:
                            	ProfService.changeEnrollmentLimit(dept);
                                break;

                            case 6:
                            	System.out.print("Enter Course Code: ");
                            	String code = sc.nextLine();
                            	ProfService.viewFeedback(dept, code);
                                break;

                            case 0:
                                break;

                            default:
                                System.out.println("Invalid choice");
                        }

                        if (c == 0) break;
                    }
                    break;

                case 3:
                              	ProfService.listEnrolledStudents(dept);
                                break;



                case 4:
                	ProfService.assignGrade(dept);
                    break;
                    
                case 5:
                	ProfService.viewSchedule(dept);
                	break;

                case 0:
                    System.out.println("Logged out successfully");
                    return;

                default:
                    System.out.println("Invalid choice");
            }
        }
    }
	
	
	
	public static void handleAdminMenu() {
		
		Scanner sc=new Scanner(System.in);

	    while (true) {

	        System.out.println("\n===== Admin Menu =====");
	        System.out.println("1. Student Management");
	        System.out.println("2. Professor Management");
	        System.out.println("3. Course Management");
	        System.out.println("4. Complaint Management");
	        System.out.println("5. Make Teaching Assistant");
	        System.out.println("6. Go Back");

	        int ch = sc.nextInt();
	        sc.nextLine();

	        switch (ch) {

	            case 1:
	                while (true) {
	                    System.out.println("\n--- Student Management ---");
	                    System.out.println("1. View Students");
	                    System.out.println("2. Add Student");
	                    System.out.println("3. Edit Student");
	                    System.out.println("4. Retrieve Records");
	                    System.out.println("5. Go Back");

	                    int s = sc.nextInt();
	                    sc.nextLine();

	                    switch (s) {
	                        case 1:
	                            AdminService.studentList();
	                            break;
	                        case 2:
	                            AdminService.addStudent();
	                            break;
	                        case 3:
	                            AdminService.editStudentDetails();
	                            break;
	                        case 4:
	                            AdminService.retrieveStudentRecords();
	                            break;
	                        
	                        case 5:
	                        	break;
	                        default:
	                            System.out.println("Invalid choice");
	                    }

	                    if (s == 5) break;
	                }
	                break;

	            case 2:
	                while (true) {
	                    System.out.println("\n--- Professor Management ---");
	                    System.out.println("1. View Professors");
	                    System.out.println("2. Add Professor");
	                    System.out.println("3. Edit Professor");
	                    System.out.println("4. Go Back");

	                    int p = sc.nextInt();
	                    sc.nextLine();

	                    switch (p) {
	                        case 1:
	                            AdminService.profList();
	                            break;
	                        case 2:
	                            AdminService.addProffesor();
	                            break;
	                        case 3:
	                            AdminService.EditProfdetails();
	                            break;
	                        case 4:
	                            break;
	                        default:
	                            System.out.println("Invalid choice");
	                    }

	                    if (p == 4) break;
	                }
	                break;

	            case 3:
	                while (true) {
	                    System.out.println("\n--- Course Management ---");
	                    System.out.println("1. Add Course");
	                    System.out.println("2. Remove Course");
	                    System.out.println("3. Edit Course");
	                    System.out.println("4. Assign Professor");
	                    System.out.println("5. Assign Schedule");
                        System.out.println("6. add Branch");
	                    System.out.println("7. Go Back");

	                    int c = sc.nextInt();
	                    sc.nextLine();

	                    switch (c) {
	                        case 1:
	                            AdminService.createCourse();
	                            break;
	                        case 2:
	                            AdminService.removeCourse();
	                            break;
	                        case 3:
	                            AdminService.editCourseDetails();
	                            break;
	                        case 4:
	                            AdminService.assignProfessorToCourse();
	                            break;
	                        case 5:
	                        	AdminService.addSchedule();
	                            break;
	                        case 6:
	                            AdminService.addBranch();
	                            break;
	                        case 7:
	                            break;
	                            
	                        default:
	                            System.out.println("Invalid choice");
	                    }

	                    if (c == 7) break;
	                }
	                break;

	            case 4:
	                while (true) {
	                    System.out.println("\n--- Complaint Management ---");
	                    System.out.println("1. View All Complaints");
	                    System.out.println("2. Search by Status");
	                    System.out.println("3. Search by Date");
	                    System.out.println("4. Close Complaint");
	                    System.out.println("5. Go Back");

	                    int cm = sc.nextInt();
	                    sc.nextLine();

	                    switch (cm) {
	                        case 1:
	                            AdminService.listAllComplaints();
	                            break;
	                        case 2:
	                            AdminService.searchComplaintsByStatus();
	                            break;
	                        case 3:
	                            AdminService.searchComplaintsByDate();
	                            break;
	                        case 4:
	                            AdminService.closeComplaint();
	                            break;
	                        case 5:
	                            break;
	                        default:
	                            System.out.println("Invalid choice");
	                    }

	                    if (cm == 5) break;
	                }
	                break;

	       
	            case 5: AdminService.makeTA(); break;
	            
	            case 6:
	                return;

	            default:
	                System.out.println("Invalid choice");
	        }
	    }
	}

    static void exitApplication() 
    {
        System.out.println("Exiting system...");
    }
}
