package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;

import controller.MealController;
import model.MealLog;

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
}