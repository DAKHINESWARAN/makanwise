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
import java.math.BigDecimal;
import java.time.LocalDate;

public class RecommendationView extends JFrame {

    private MealController mealController = new MealController();
    private BudgetController budgetController = new BudgetController();

    private int userId;
    private JLabel limitLabel;
    private JTextField searchField;
    private JComboBox<String> categoryBox;
    private JCheckBox overLimitBox;
    private DefaultTableModel tableModel;
    private JTable mealTable;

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

        mealTable = new JTable(tableModel);
        mealTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(mealTable), BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        JButton logButton = new JButton("Log Meal");
        logButton.addActionListener(e -> logSelectedMeal());

        JPanel bottomPanel = new JPanel(new FlowLayout());

        JButton historyButton = new JButton("Meal History");

        historyButton.addActionListener(e -> {

            new MealLogView(this, userId).setVisible(true);

            loadMeals();
        });

        bottomPanel.add(logButton);
        bottomPanel.add(historyButton);
        bottomPanel.add(closeButton);

        add(bottomPanel, BorderLayout.SOUTH);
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

        String search = searchField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        boolean showOverLimit = overLimitBox.isSelected();

        try {

            BigDecimal dailyRemaining =
                    mealController.getDailyRemaining(budget);

            BigDecimal weeklyRemaining =
                    mealController.getWeeklyRemaining(budget);

            BigDecimal perMealLimit =
                    mealController.getAffordableMealLimit(
                            budget, dailyRemaining, weeklyRemaining);

            limitLabel.setText(String.format(
                    "Per-meal limit: RM%.2f | Today remaining: RM%.2f"
                    + " | Week remaining: RM%.2f",
                    perMealLimit, dailyRemaining, weeklyRemaining));

            for (MenuItem meal : mealController.getRecommendedMeals(
                    perMealLimit.doubleValue(), search,
                    category, showOverLimit)) {

                BigDecimal price = BigDecimal.valueOf(meal.getPrice())
                        .setScale(2, java.math.RoundingMode.HALF_UP);

                String status = price.compareTo(perMealLimit) > 0
                        ? "Over Limit" : "Within Limit";

                tableModel.addRow(new Object[] {
                        meal.getItemId(),
                        meal.getName(),
                        meal.getCategory(),
                        price,
                        status
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load meals.");

            e.printStackTrace();
        }
    }
    
    private void logSelectedMeal() {

        int row = mealTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a meal first.");
            return;
        }

        int itemId = (int) tableModel.getValueAt(row, 0);
        String mealName = (String) tableModel.getValueAt(row, 1);
        BigDecimal price = (BigDecimal) tableModel.getValueAt(row, 3);

        Budget budget = budgetController.getCurrentBudget(userId);

        if (budget == null) {
            JOptionPane.showMessageDialog(this,
                    "Please set your weekly budget first.");
            return;
        }

        try {

            BigDecimal dailyRemaining =
                    mealController.getDailyRemaining(budget);

            BigDecimal weeklyRemaining =
                    mealController.getWeeklyRemaining(budget);

            BigDecimal limit =
                    mealController.getAffordableMealLimit(
                            budget, dailyRemaining, weeklyRemaining);

            if (price.compareTo(limit) > 0) {

                int confirm = JOptionPane.showConfirmDialog(this,
                        "This meal exceeds your current budget limit."
                        + "\nDo you still want to log this meal?",
                        "Budget Warning",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            boolean saved = mealController.logMeal(
                    userId, itemId, mealName, price, LocalDate.now());

            if (saved) {
                JOptionPane.showMessageDialog(this,
                        "Meal logged successfully!");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Meal information has changed or is unavailable.");
            }

            loadMeals();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to log meal.");

            e.printStackTrace();
        }
    }
}