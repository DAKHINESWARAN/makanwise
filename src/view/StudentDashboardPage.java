package view;

import javax.swing.*;
import util.CurrentUser;

public class StudentDashboardPage extends JFrame {
	public StudentDashboardPage() {
		setTitle("Student Page");
		setSize(500, 400);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		add(new JLabel("Welcome " + CurrentUser.getCurrentUser().getName(), SwingConstants.CENTER));
	}
}