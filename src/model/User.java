package model;

public class User {
	private int id;
	private String username;
	private String role;
	
	public User(int id, String username, String role) {
		this.id = id;
		this.username = username;
		this.role = role;
	}
	
	public void setId(int id) {
		this.id = id;
	}
	
	public int getId() {
		return id;
	}
	
	public void setName(String username) {
		this.username = username;
	}
	
	public String getName() {
		return username;
	}
	
	public void setRole(String role) {
		this.role = role;
	}
	
	public String getRole() {
		return role;
	}
	
}
