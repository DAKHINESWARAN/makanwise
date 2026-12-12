package util;

import java.security.MessageDigest;

public class PasswordHashing {
	// use static when the method (hash) doesn't need an object, like user cannot use static because it need id, name etc (object)
	public static String hash(String password) {
		try {
			MessageDigest scramble = MessageDigest.getInstance("SHA-256");
			byte[] bytes = scramble.digest(password.getBytes("UTF-8")); // turn pw into numbers and give to machine and machine scramble it
			StringBuilder notepad = new StringBuilder(); // a place to write the scrambled text
			
			for (byte b:bytes) {
				notepad.append(String.format("%02x",b)); // turn it to hex form
			}
			return notepad.toString();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
