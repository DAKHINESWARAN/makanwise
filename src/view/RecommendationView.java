package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.sql.SQLException;

import controller.MealController;
import controller.BudgetController;
import model.Budget;
import model.MenuItem;

public class RecommendationView extends JFrame {

    private MealController mealController = new MealController();
    private BudgetController budgetController = new BudgetController();

    private int userId;
    private JLabel limitLabel;
    private DefaultTableModel tableModel;

    public RecommendationView(int userId) {

        this.userId = userId;

        setTitle("MakanWise - Meal Recommendations");
        setSize(650, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        limitLabel = new JLabel("Per-meal limit: RM0.00");

        String[] columns = {
                "Meal ID", "Meal Name", "Category", "Price (RM)"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable mealTable = new JTable(tableModel);

        add(limitLabel, BorderLayout.NORTH);
        add(new JScrollPane(mealTable), BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        add(closeButton, BorderLayout.SOUTH);

        loadMeals();
    }

    private void loadMeals() {

        tableModel.setRowCount(0);

        Budget budget = budgetController.getCurrentBudget(userId);

        if (budget == null) {
            limitLabel.setText("No weekly budget found.");

            JOptionPane.showMessageDialog(this,
                    "Please set your weekly budget first.");
            return;
        }

        double perMealLimit = budgetController.calculatePerMealLimit(
                budget.getWeeklyAmount());

        limitLabel.setText(String.format(
                "Per-meal limit: RM%.2f", perMealLimit));

        try {
            for (MenuItem meal :
                    mealController.getRecommendedMeals(perMealLimit)) {

                tableModel.addRow(new Object[] {
                        meal.getItemId(),
                        meal.getName(),
                        meal.getCategory(),
                        String.format("%.2f", meal.getPrice())
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load meals.");

            e.printStackTrace();
        }
    }
}