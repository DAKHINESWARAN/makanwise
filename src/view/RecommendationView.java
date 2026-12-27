package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
    private JTextField searchField;
    private JComboBox<String> categoryBox;
    private JCheckBox overLimitBox;
    private DefaultTableModel tableModel;

    public RecommendationView(int userId) {

        this.userId = userId;

        setTitle("MakanWise - Meal Recommendations");
        setSize(850, 450);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        limitLabel = new JLabel("Per-meal limit: RM0.00");

        searchField = new JTextField(12);
        JButton searchButton = new JButton("Search");

        categoryBox = new JComboBox<>();
        categoryBox.addItem("All");

        overLimitBox = new JCheckBox("Show meals over my limit");

        JPanel filterPanel = new JPanel(new FlowLayout());

        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryBox);
        filterPanel.add(overLimitBox);

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(limitLabel);
        topPanel.add(filterPanel);

        String[] columns = {
                "Meal ID", "Meal Name", "Category",
                "Price (RM)", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable mealTable = new JTable(tableModel);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(mealTable), BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        add(closeButton, BorderLayout.SOUTH);

        loadCategories();

        searchButton.addActionListener(e -> loadMeals());
        searchField.addActionListener(e -> loadMeals());
        categoryBox.addActionListener(e -> loadMeals());
        overLimitBox.addActionListener(e -> loadMeals());

        loadMeals();
    }

    private void loadCategories() {

        try {
            for (String category : mealController.getCategories()) {
                categoryBox.addItem(category);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load categories.");
            e.printStackTrace();
        }
    }

    private void loadMeals() {

        tableModel.setRowCount(0);

        Budget budget = budgetController.getCurrentBudget(userId);

        if (budget == null) {
            limitLabel.setText("No weekly budget found.");
            return;
        }

        double perMealLimit = budgetController.calculatePerMealLimit(
                budget.getWeeklyAmount());

        limitLabel.setText(String.format(
                "Per-meal limit: RM%.2f", perMealLimit));

        String search = searchField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        boolean showOverLimit = overLimitBox.isSelected();

        try {
            for (MenuItem meal : mealController.getRecommendedMeals(
                    perMealLimit, search, category, showOverLimit)) {

                String status;

                if (meal.getPrice() > perMealLimit) {
                    status = "Over Limit";
                } else {
                    status = "Within Limit";
                }

                tableModel.addRow(new Object[] {
                        meal.getItemId(),
                        meal.getName(),
                        meal.getCategory(),
                        String.format("%.2f", meal.getPrice()),
                        status
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load meals.");
            e.printStackTrace();
        }
    }
}