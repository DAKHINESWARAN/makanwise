package controller;

import java.sql.*; // database tool (Statement etc)
import model.User;
import util.Database;
import util.PasswordHashing;	

public class AuthController {
	// check if the username is taken or not
	public boolean checkUsernameExist(String username) {
		// check username statement
		String sql = "SELECT id FROM users WHERE username = ?";
		
		// call the database and get the statement ready
		try (Connection c = Database.getConnection();
			 PreparedStatement ps = c.prepareStatement(sql)) {
			// fill the first ? (username)
			ps.setString(1, username); 
			return ps.executeQuery().next(); // sends the SELECT and next is to move row by row and check
		} catch (SQLException e) {
			e.printStackTrace();
			return true;
		}
	}
	
	// sign up
	public boolean register(String username, String password, String role) {
		if (checkUsernameExist(username)) {
			return false;
		}
		
		// add user statement
		String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
		
		// same as above one
		try (Connection c = Database.getConnection();
			 PreparedStatement ps = c.prepareStatement(sql)) {
			
			// same as above one
			ps.setString(1, username);
			ps.setString(2,  PasswordHashing.hash(password));
			ps.setString(3,  role);
			ps.executeUpdate(); // sends the INSERT
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	// log in
	public User login(String username, String password) {
		// log in statement
		String sql = "SELECT id, username, role FROM users + WHERE username = ? AND password = ? AND is_deleted = 0";
		
		try (Connection c = Database.getConnection();
			 PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, username);
			ps.setString(2,  PasswordHashing.hash(password));
			
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return new User(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return null; // if wrong username/password
	}
	
	public static void main(String[] args) {
	    AuthController a = new AuthController();
	    System.out.println(a.register("waran", "1234", "STUDENT"));
	    System.out.println(a.login("waran", "1234") != null);
	}
}
