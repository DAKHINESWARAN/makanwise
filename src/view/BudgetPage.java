package view;

import controller.BudgetController;
import model.Budget;
import util.CurrentUser;
import javax.swing.*;
import java.awt.*;

public class BudgetPage extends JFrame {
	private JTextField weeklyBox = new JTextField(10);
	private JLabel dailyLabel = new JLabel("-");
	private JLabel perMealLabel = new JLabel("-");
	private JTextField moneyLeftBox = new JTextField(10);
	private JTextField avgSpentBox = new JTextField(10);
	private JLabel leftoverLabel = new JLabel("-");
	private BudgetController budgetController = new BudgetController();
	
	public BudgetPage() {
		setTitle("Weekly Budget");
		setSize(420, 430);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		
		JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
		form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		
		form.add(new JLabel("Weekly budget (RM):"));
        form.add(weeklyBox);
        form.add(new JLabel("Daily limit:"));
        form.add(dailyLabel);
        form.add(new JLabel("Per meal limit:"));
        form.add(perMealLabel);
        
        JButton saveButton = new JButton("Save Budget");
        JButton backButton = new JButton("Back");
        form.add(saveButton);
        form.add(backButton);
        
        form.add(new JLabel("Leftover Calculator"));
        form.add(new JLabel(""));
        form.add(new JLabel("Money left (RM):"));
        form.add(moneyLeftBox);
        form.add(new JLabel("Average spent per day (RM):"));
        form.add(avgSpentBox);
        form.add(new JLabel("Money will last:"));
        form.add(leftoverLabel);

        JButton calculateButton = new JButton("Calculate");
        form.add(calculateButton);
        form.add(new JLabel(""));	
        add(form);
        
        saveButton.addActionListener(e -> handleSave());
        calculateButton.addActionListener(e -> handleCalculate());
        backButton.addActionListener(e -> {
            new StudentDashboardPage().setVisible(true);
            dispose();
        });

        loadBudget();
    }
	
	// show the budget set by student this week if they already set it
    private void loadBudget() {
        int userId = CurrentUser.getCurrentUser().getId();
        Budget b = budgetController.getCurrentBudget(userId);
        if (b != null) {
            weeklyBox.setText(String.valueOf(b.getWeeklyAmount()));
            showLimits(b.getWeeklyAmount());
        }
    }

    private void showLimits(double weekly) {
        dailyLabel.setText(String.format("RM %.2f", budgetController.calculateDailyLimit(weekly)));
        perMealLabel.setText(String.format("RM %.2f", budgetController.calculatePerMealLimit(weekly)));
    }

    private void handleSave() {
        try {
            double weekly = Double.parseDouble(weeklyBox.getText().trim());
            if (weekly <= 0) {
                JOptionPane.showMessageDialog(this, "Budget must be more than 0.");
                return;
            }
            int userId = CurrentUser.getCurrentUser().getId();
            if (budgetController.saveBudget(userId, weekly)) {
                showLimits(weekly);
                JOptionPane.showMessageDialog(this, "Budget saved!");
            } else {
                JOptionPane.showMessageDialog(this, "Could not save the budget.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.");
        }
    }

    private void handleCalculate() {
        try {
            double moneyLeft = Double.parseDouble(moneyLeftBox.getText().trim());
            double avgSpent = Double.parseDouble(avgSpentBox.getText().trim());
            if (moneyLeft < 0 || avgSpent <= 0) {
                JOptionPane.showMessageDialog(this, "Money left can't be negative, and average spending must be more than 0.");
                return;
            }
            double days = budgetController.calculateLeftoverDays(moneyLeft, avgSpent);
            leftoverLabel.setText(String.format("%.1f days", days));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers.");
        }
    }
}
