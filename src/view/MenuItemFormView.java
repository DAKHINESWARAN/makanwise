package view;

import controller.VendorController;
import model.MenuItem;
import javax.swing.*;
import java.awt.*;

public class MenuItemFormView extends JDialog {
    private JTextField nameField = new JTextField(18);
    private JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Rice", "Noodles", "Drinks", "Snacks", "Western", "Other"});
    private JTextField priceField = new JTextField(18);
    private JComboBox<String> statusBox = new JComboBox<>(new String[]{"Available", "Sold Out"});

    private VendorController vendorController;
    private int vendorId;
    private MenuItem existingItem;
    private boolean saved = false;

    public MenuItemFormView(JFrame parent, VendorController controller, int vendorId, MenuItem itemToEdit) {
        super(parent, itemToEdit == null ? "Add New Menu Item" : "Edit Menu Item", true);
        this.vendorController = controller;
        this.vendorId = vendorId;
        this.existingItem = itemToEdit;

        setSize(380, 260);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        formPanel.add(new JLabel("Food Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryBox);

        formPanel.add(new JLabel("Price (RM):"));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusBox);

        if (existingItem != null) {
            nameField.setText(existingItem.getName());
            categoryBox.setSelectedItem(existingItem.getCategory());
            priceField.setText(String.format("%.2f", existingItem.getPrice()));
            statusBox.setSelectedItem(existingItem.getStatus());
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        saveBtn.addActionListener(e -> handleSave());
        cancelBtn.addActionListener(e -> dispose());

        add(formPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void handleSave() {
        String name = nameField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String priceText = priceField.getText().trim();
        String status = (String) statusBox.getSelectedItem();

        if (name.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Price cannot be negative.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for price.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success;
        if (existingItem == null) {
            MenuItem newItem = new MenuItem(vendorId, name, category, price, status);
            success = vendorController.addMenuItem(newItem);
        } else {
            existingItem.setName(name);
            existingItem.setCategory(category);
            existingItem.setPrice(price);
            existingItem.setStatus(status);
            success = vendorController.updateMenuItem(existingItem);
        }

        if (success) {
            saved = true;
            JOptionPane.showMessageDialog(this, "Menu item saved successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Database error while saving item.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
