package view;

import util.CurrentUser;
import javax.swing.*;
import java.awt.*;

public class StudentDashboardPage extends JFrame {
	public StudentDashboardPage() {
		setTitle("Student Page");
		setSize(500, 400);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		
        JLabel welcome = new JLabel("Welcome " + CurrentUser.getCurrentUser().getName(), SwingConstants.CENTER);
        welcome.setFont(welcome.getFont().deriveFont(18f));
        welcome.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton budgetButton = new JButton("Set Weekly Budget");
        JButton mealsButton = new JButton("Meals");        JButton rewardsButton = new JButton("Rewards & Reports (coming soon)");
        JButton logoutButton = new JButton("Log Out");
       
        rewardsButton.setEnabled(false);   // later M4 will do so set false first

        JPanel buttons = new JPanel(new GridLayout(0, 1, 10, 10));
        buttons.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        buttons.add(budgetButton);
        buttons.add(mealsButton);
        buttons.add(rewardsButton);
        buttons.add(logoutButton);

        add(welcome, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);

        budgetButton.addActionListener(e -> {
            new BudgetPage().setVisible(true);
            dispose();
        });
        
        mealsButton.addActionListener(e -> {

            RecommendationView meals = new RecommendationView(
                    CurrentUser.getCurrentUser().getId());

            meals.addWindowListener(new java.awt.event.WindowAdapter() {

                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    new StudentDashboardPage().setVisible(true);
                }
            });

            meals.setVisible(true);
            dispose();
        });
        
        logoutButton.addActionListener(e -> {
            CurrentUser.logOut();
            new LoginPage().setVisible(true);
            dispose();
        });
    }
}