package view;

import controller.AuthController;
import javax.swing.*;
import java.awt.*;

public class SignUpPage extends JFrame {
	private JTextField usernameBox = new JTextField(15);
	private JPasswordField passwordBox = new JPasswordField(15);
	private JPasswordField confirmPasswordBox = new JPasswordField(15);
	private JComboBox<String> roleBox = new JComboBox<>(new String[] {"STUDENT", "VENDOR"});
	private AuthController auth = new AuthController();
	
	public SignUpPage() {
		setTitle("Makanwise Sign Up Page");
		setSize(350, 300);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		
		JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
		form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		form.add(new JLabel("Username:"));
		form.add(usernameBox);
		form.add(new JLabel("Password:"));
		form.add(passwordBox);
		form.add(new JLabel("Confirm Password:"));
		form.add(confirmPasswordBox);
		form.add(new JLabel("My Role Is:"));
		form.add(roleBox);
		
		JButton registerButton = new JButton("Register");
		JButton backButton = new JButton("Back");
		form.add(registerButton);
		form.add(backButton);
		add(form);
		
		registerButton.addActionListener(e -> Register());
		backButton.addActionListener(e -> {
			new LoginPage().setVisible(true);
			dispose();
		});
	}
	
	public void Register() {
		String username = usernameBox.getText().trim();
		String password = new String(passwordBox.getPassword());
		String confirmPassword = new String(confirmPasswordBox.getPassword());
		String role = (String) roleBox.getSelectedItem();
		
		if (username.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(this, "You Cannot Leave The Field Empty!");
			return;
		}
		if (!password.equals(confirmPassword)) {
			JOptionPane.showMessageDialog(this, "Your Password Is Incorrect!");
			return;
		}
		
		if (auth.register(username, password, role)) {
			JOptionPane.showMessageDialog(this, "Account Created Successfully! Please Log In.");
			new LoginPage().setVisible(true);
			dispose();
		}
		else {
			JOptionPane.showMessageDialog(this,  "Username Is Taken! Pick Another One.");
		}
	}
}
