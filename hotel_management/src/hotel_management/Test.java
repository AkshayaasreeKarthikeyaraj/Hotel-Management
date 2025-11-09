package hotel_management;
import java.sql.Connection;
import java.sql.DriverManager;

class Test{
	public static void main(String[] args) {
	        try {
	            String url = "jdbc:oracle:thin:@Akshu006:1521:orcl";
	            String username = "system";
	            String password = "Jerry786";
	            Connection conn = DriverManager.getConnection(url, username, password);
	            System.out.println("Connection successful!");
	            conn.close();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	}
