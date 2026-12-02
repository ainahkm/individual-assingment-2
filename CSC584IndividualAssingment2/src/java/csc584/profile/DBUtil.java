package csc584.profile;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** class untuk database connection (JDBC), Servlet panggil getConnection() everytime nak access datbase so ni function kelas ni */

public class DBUtil 
{
    private static final String URL  = "jdbc:derby://localhost:1527/StudentProfilesDB";
    private static final String USER = "app";
    private static final String PASS = "app";
    
    /* nk try check connection ke database StudentProfilesDB */
    public static Connection getConnection() throws SQLException 
    {
        try 
        { /* dia load Derby JDBC driver kt sini*/
            Class.forName("org.apache.derby.jdbc.ClientDriver");
        } 
        catch (ClassNotFoundException e) 
        {
            throw new SQLException("Derby driver not found. Add the 'Java DB Driver' library to the project.", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}