package view;

import controller.VendorController;
import model.MenuItem;
import util.CurrentUser;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VendorDashboardView extends JFrame {
    private JTextField searchBox = new JTextField(15);
    private DefaultTableModel tableModel;
    private JTable menuTable;
    private VendorController vendorController = new VendorController();
    private List<MenuItem> currentItems = new ArrayList<>();

    public VendorDashboardView() {
        setTitle("MakanWise Vendor - Dashboard");
        setSize(650, 440);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        int vendorId = getLoggedInVendorId();
        String username = (CurrentUser.getCurrentUser() != null) ? CurrentUser.getCurrentUser().getUsername() : "Vendor";

        // Top Panel: Welcome + Search
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JButton searchBtn = new JButton("Search");
        JButton resetBtn = new JButton("Reset");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchBox);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // Center Panel: Menu Items Table
        String[] columns = {"ID", "Food Name", "Category", "Price (RM)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        menuTable = new JTable(tableModel);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(menuTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Bottom Panel: CRUD Buttons + Logout
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addBtn = new JButton("Add Item");
        JButton editBtn = new JButton("Edit Item");
        JButton deleteBtn = new JButton("Delete Item");
        JButton logoutBtn = new JButton("Logout");

        bottomPanel.add(addBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(logoutBtn);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button Actions
        addBtn.addActionListener(e -> {
            MenuItemFormView form = new MenuItemFormView(this, vendorController, vendorId, null);
            form.setVisible(true);
            if (form.isSaved()) {
                loadMenuItems(vendorId);
            }
        });

        editBtn.addActionListener(e -> {
            int row = menuTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select an item to edit.");
                return;
            }
            MenuItem selected = currentItems.get(row);
            MenuItemFormView form = new MenuItemFormView(this, vendorController, vendorId, selected);
            form.setVisible(true);
            if (form.isSaved()) {
                loadMenuItems(vendorId);
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = menuTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select an item to delete.");
                return;
            }
            MenuItem selected = currentItems.get(row);
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete "" + selected.getName() + ""?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                if (vendorController.softDeleteMenuItem(selected.getItemId(), vendorId)) {
                    loadMenuItems(vendorId);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete item.");
                }
            }
        });

        searchBtn.addActionListener(e -> {
            String keyword = searchBox.getText().trim();
            if (keyword.isEmpty()) {
                loadMenuItems(vendorId);
            } else {
                currentItems = vendorController.searchMenuItems(vendorId, keyword);
                refreshTable();
            }
        });

        resetBtn.addActionListener(e -> {
            searchBox.setText("");
            loadMenuItems(vendorId);
        });

        logoutBtn.addActionListener(e -> {
            CurrentUser.setCurrentUser(null);
            new LoginPage().setVisible(true);
            dispose();
        });

        loadMenuItems(vendorId);
    }

    private int getLoggedInVendorId() {
        if (CurrentUser.getCurrentUser() != null) {
            return CurrentUser.getCurrentUser().getId();
        }
        return 1;
    }

    private void loadMenuItems(int vendorId) {
        currentItems = vendorController.getVendorMenuItems(vendorId);
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (MenuItem item : currentItems) {
            tableModel.addRow(new Object[]{
                item.getItemId(),
                item.getName(),
                item.getCategory(),
                String.format("%.2f", item.getPrice()),
                item.getStatus()
            });
        }
    }
}
