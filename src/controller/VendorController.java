package controller;

import model.MenuItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VendorController {
    private static final String URL = "jdbc:mysql://localhost:3306/makanwise";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Create: Add a new menu item
    public boolean addMenuItem(MenuItem item) {
        String sql = "INSERT INTO menu_items (vendor_id, name, category, price, status, is_deleted) VALUES (?, ?, ?, ?, ?, 0)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getVendorId());
            stmt.setString(2, item.getName());
            stmt.setString(3, item.getCategory());
            stmt.setDouble(4, item.getPrice());
            stmt.setString(5, item.getStatus());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Read: Get all active (non-deleted) menu items for a vendor
    public List<MenuItem> getVendorMenuItems(int vendorId) {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE vendor_id = ? AND is_deleted = 0 ORDER BY item_id DESC";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vendorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Search: Filter vendor's active menu items by name or category
    public List<MenuItem> searchMenuItems(int vendorId, String keyword) {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE vendor_id = ? AND is_deleted = 0 AND (name LIKE ? OR category LIKE ?) ORDER BY item_id DESC";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vendorId);
            String pattern = "%" + keyword + "%";
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Update: Edit an existing menu item
    public boolean updateMenuItem(MenuItem item) {
        String sql = "UPDATE menu_items SET name = ?, category = ?, price = ?, status = ? WHERE item_id = ? AND vendor_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCategory());
            stmt.setDouble(3, item.getPrice());
            stmt.setString(4, item.getStatus());
            stmt.setInt(5, item.getItemId());
            stmt.setInt(6, item.getVendorId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Soft Delete: Mark item as deleted (is_deleted = 1)
    public boolean softDeleteMenuItem(int itemId, int vendorId) {
        String sql = "UPDATE menu_items SET is_deleted = 1 WHERE item_id = ? AND vendor_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            stmt.setInt(2, vendorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private MenuItem mapRow(ResultSet rs) throws SQLException {
        return new MenuItem(
            rs.getInt("item_id"),
            rs.getInt("vendor_id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getDouble("price"),
            rs.getString("status"),
            rs.getBoolean("is_deleted")
        );
    }
}
