import java.sql.*;

public class TestDB {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/minisocial?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String pass = "Manyu@2007"; // your MySQL password if you have one

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, pass);
            System.out.println("Connected successfully!");

            PreparedStatement ps = conn.prepareStatement("INSERT INTO posts (username, content) VALUES (?, ?)");
            ps.setString(1, "tester");
            ps.setString(2, "test post from java");
            ps.executeUpdate();
            System.out.println("Inserted post!");

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
