package view;

import controller.AuthController;
import model.User;
import util.CurrentUser;
import javax.swing.*;
import java.awt.*;

public class LoginPage extends JFrame {
	private JTextField usernameBox = new JTextField(15);
	private JPasswordField passwordBox = new JPasswordField(15);
	private AuthController auth = new AuthController();
	
	public LoginPage() {
		setTitle("MakanWise Login Page");
		setSize(350, 220);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		
		JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
		form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		form.add(new JLabel("Username:"));
		form.add(usernameBox);
		form.add(new JLabel("Password:"));
		form.add(passwordBox);
		
		JButton loginButton = new JButton("Log In");
		JButton signUpButton = new JButton("Sign Up");
		form.add(loginButton);
		form.add(signUpButton);
		add(form);
		
		loginButton.addActionListener(e -> loginFeature());
		signUpButton.addActionListener(e -> {
			new SignUpPage().setVisible(true);
			dispose();
		});
	}
	
	private void loginFeature() {
		String username = usernameBox.getText().trim();
		String password = new String(passwordBox.getPassword());
		
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in both fields.");
            return;
        }

        User u = auth.login(username, password);
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Wrong username or password.");
            return;
        }
		
		CurrentUser.setCurrentUser(u);
		if(u.getRole().equals("STUDENT")) {
			new StudentDashboardPage().setVisible(true);
		}
		else {
			new VendorDashboardPage().setVisible(true);
		}
		dispose();
	}
	
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
	}
}
