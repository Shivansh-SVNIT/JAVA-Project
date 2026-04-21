package student;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GenericFeedBackSystem<T>
{
    private T feedback;

    public void setFeedback(T feedback) 
    {
        this.feedback = feedback;
    }

    public T getFeedback() 
    {
        return feedback;
    }


    public void saveInDB(String proffId, String SID, String CourseCode)
    {
        String url = "jdbc:mysql://localhost:3306/"+Student.dpt;
        String user = "root";
        String pass = "root";

        try 
        {
            Connection con = DriverManager.getConnection(url, user, pass);

            String query = "INSERT INTO FeedBack (proffId, SID, CourseCode, feedback) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, proffId);
            ps.setString(2, SID);
            ps.setString(3, CourseCode);
            ps.setString(4, feedback.toString());

            ps.executeUpdate();
            con.close();
        } 
        catch (Exception e) 
        {
            System.out.println(e.getMessage());
        }


    }

    public void displayFeedback(String branch, String proffId, String CourseCode)
    {
        String url = "jdbc:mysql://localhost:3306/"+branch;
        String user = "root";
        String pass = "root";
        try 
        {
            Connection con = DriverManager.getConnection(url, user, pass);

            String query = "SELECT feedback FROM FeedBack WHERE proffId=? AND CourseCode=?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, proffId);
            ps.setString(2, CourseCode);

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
            }

            con.close(); 

        }
        catch (SQLException e) 
        {
            System.out.println("Error retrieving feedback: " + e.getMessage());
        }
        
        
        

    }

    
}
