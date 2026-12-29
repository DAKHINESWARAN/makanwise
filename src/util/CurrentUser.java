package util;

import model.User;

// remember who logged in so can know the current user
public class CurrentUser {
	private static User currentUser;
	
	public static void setCurrentUser(User user) {
		currentUser = user;
	}
	
	public static User getCurrentUser() {
		return currentUser;
	}
	
	public static void logOut() {
		currentUser = null;
	}
}
