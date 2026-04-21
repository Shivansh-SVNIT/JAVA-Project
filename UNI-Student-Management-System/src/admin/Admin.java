package admin;


import student.AuthInterface;
import frontEnd.DBSetup;
import java.sql.*;


public class Admin implements AuthInterface 
{

    private static String  DeveloperName = "a";
    private static String  DeveloperPassword = "b";

    public boolean login(String email, String password) {

        if (email.equals(DeveloperName) && password.equals(DeveloperPassword)) 
        {
            System.out.println("Developer login successful (Creating Admin DB if not exist)");
            //create admin database and tables if not exist
            DBSetup.CreateAdminDB();
            //Creating One Admin
            AdminService.addAdmin();
            return false;
        }
        else 
        {
            String url="jdbc:mysql://localhost:3306/AdminDB";
            String user="root";
            String pass="root";

            try {
                Connection con = DriverManager.getConnection(url, user, pass);

                String query = "SELECT email FROM admin WHERE email=? AND password=?";
                PreparedStatement ps = con.prepareStatement(query);

                ps.setString(1, email.trim());
                ps.setString(2, password.trim());

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    System.out.println("Admin login successful");
                    con.close();
                    return true;
                }

                con.close();

            } catch(Exception e) {
                System.out.println(e.getMessage());
            }

            return false;

        }    
        
    }

    public void logout() {
        System.out.println("Admin logged out successfully");
    }

	@Override
	public boolean login(String dept, String email, String password) 
    {
		// TODO Auto-generated method stub
		return false;
	}
}
