package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;

import controller.MealController;
import model.MealLog;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.awt.GridLayout;

public class MealLogView extends JDialog {

    private MealController mealController = new MealController();

    private int userId;
    private JTable logTable;
    private DefaultTableModel tableModel;

    public MealLogView(JFrame parent, int userId) {

        super(parent, "MakanWise - Meal History", true);

        this.userId = userId;

        setSize(650, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);

        String[] columns = {
                "Log ID", "Meal Name", "Price (RM)", "Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        logTable = new JTable(tableModel);
        logTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(logTable), BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> editLog());

        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteLog());

        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(closeButton);

        add(bottomPanel, BorderLayout.SOUTH);

        loadLogs();
    }

    private void loadLogs() {

        tableModel.setRowCount(0);

        try {

            for (MealLog log : mealController.getMealLogs(userId)) {

                tableModel.addRow(new Object[] {
                        log.getLogId(),
                        log.getMealName(),
                        log.getPrice(),
                        log.getMealDate()
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load meal history.");

            e.printStackTrace();
        }
    }
    
    private void editLog() {

        int row = logTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a meal log first.");
            return;
        }

        int logId = (int) tableModel.getValueAt(row, 0);

        JTextField priceField = new JTextField(
                tableModel.getValueAt(row, 2).toString());

        JTextField dateField = new JTextField(
                tableModel.getValueAt(row, 3).toString());

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));

        panel.add(new JLabel("Price (RM):"));
        panel.add(priceField);

        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);

        int result = JOptionPane.showConfirmDialog(this,
                panel, "Edit Meal Log",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            BigDecimal price = new BigDecimal(
                    priceField.getText().trim())
                    .setScale(2, java.math.RoundingMode.UNNECESSARY);

            LocalDate date = LocalDate.parse(
                    dateField.getText().trim());

            if (price.signum() < 0
                    || price.compareTo(new BigDecimal("99999999.99")) > 0
                    || date.isAfter(LocalDate.now())) {

                JOptionPane.showMessageDialog(this,
                        "Please enter a valid price and date.");
                return;
            }

            if (mealController.updateMealLog(
                    userId, logId, price, date)) {

                JOptionPane.showMessageDialog(this,
                        "Meal log updated successfully.");

                loadLogs();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Meal log could not be updated.");
            }

        } catch (NumberFormatException | ArithmeticException
                | java.time.format.DateTimeParseException e) {

            JOptionPane.showMessageDialog(this,
                    "Enter a valid price and date (YYYY-MM-DD).");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to update meal log.");

            e.printStackTrace();
        }
    }
    
    private void deleteLog() {

        int row = logTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a meal log first.");
            return;
        }

        int logId = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this meal log?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (mealController.deleteMealLog(userId, logId)) {

                JOptionPane.showMessageDialog(this,
                        "Meal log deleted successfully.");

                loadLogs();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Meal log could not be deleted.");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to delete meal log.");

            e.printStackTrace();
        }
    }
}