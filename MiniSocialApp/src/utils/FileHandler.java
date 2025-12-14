package utils;

import java.sql.*;
import java.util.*;

public class FileHandler {

    // Save new user
    public static void saveUser(String username, String password) {
        String query = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            System.out.println("User saved: " + username);
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.out.println("Username already exists!");
            } else {
                e.printStackTrace();
            }
        }
    }

    // Validate login
    public static boolean validateUser(String username, String password) {
        String query = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Save post to database
    public static void savePost(String username, String content) {
        String query = "INSERT INTO posts (username, content, created_at) VALUES (?, ?, NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            ps.setString(2, content);
            ps.executeUpdate();
            System.out.println("Post saved for user: " + username);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Retrieve all posts
    public static List<String[]> getAllPosts() {
        List<String[]> posts = new ArrayList<>();
        String query = "SELECT username, content, created_at FROM posts ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                posts.add(new String[]{
                        rs.getString("username"),
                        rs.getString("content"),
                        rs.getString("created_at")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return posts;
    }
}
