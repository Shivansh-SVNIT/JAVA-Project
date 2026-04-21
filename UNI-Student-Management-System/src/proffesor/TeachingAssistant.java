package proffesor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;



import student.StudentService;

public class TeachingAssistant extends StudentService {

    static String currentTAId;
    


    public void assistInGrading(String dept,String courseCode, String className) {

    	String url = "jdbc:mysql://localhost:3306/"+dept;
        String user = "root";
        String pass = "root";
		Scanner sc=new Scanner(System.in);
		
        try {
            Connection con = DriverManager.getConnection(url, user, pass);

            String query =
                "SELECT sc.sid, s.name FROM Student_Course sc " +
                "JOIN Students s ON sc.sid=s.sid " +
                "WHERE sc.code=? AND s.class_name=?";

            PreparedStatement ps = ((java.sql.Connection) con).prepareStatement(query);

            ps.setString(1, courseCode);
            ps.setString(2, className);

            ResultSet rs = ps.executeQuery();

            Scanner scn = new Scanner(System.in);

            while (rs.next()) {

                String sid = rs.getString("sid");
                String name = rs.getString("name");

                System.out.print("Enter grade for " + name + " (" + sid + "): ");
                String grade = scn.nextLine();

                String update =
                    "UPDATE Student_Course SET grade=? WHERE sid=? AND code=?";

                PreparedStatement ps2 = ((java.sql.Connection) con).prepareStatement(update);

                ps2.setString(1, grade);
                ps2.setString(2, sid);
                ps2.setString(3, courseCode);

                ps2.executeUpdate();
            }

            System.out.println("TA grading completed");

            con.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}