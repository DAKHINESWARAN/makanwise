package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.MenuItem;
import util.Database;

public class MealController {

    public List<MenuItem> getRecommendedMeals(double perMealLimit)
            throws SQLException {

        return getRecommendedMeals(perMealLimit, "", "All", false);
    }

    public List<MenuItem> getRecommendedMeals(double perMealLimit,
            String search, String category, boolean showOverLimit)
            throws SQLException {

        List<MenuItem> meals = new ArrayList<>();

        String sql = "SELECT * FROM menu_items "
                + "WHERE is_deleted = 0 "
                + "AND status = 'Available' "
                + "AND LOWER(name) LIKE LOWER(?) "
                + "AND (? = 'All' OR category = ?) "
                + "AND (? = 1 OR price <= ?) "
                + "ORDER BY price ASC";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "%" + search + "%");
            ps.setString(2, category);
            ps.setString(3, category);
            ps.setBoolean(4, showOverLimit);
            ps.setDouble(5, perMealLimit);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    MenuItem item = new MenuItem(
                            rs.getInt("item_id"),
                            rs.getInt("vendor_id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getString("status"),
                            rs.getBoolean("is_deleted")
                    );

                    meals.add(item);
                }
            }
        }

        return meals;
    }

    public List<String> getCategories() throws SQLException {

        List<String> categories = new ArrayList<>();

        String sql = "SELECT DISTINCT category FROM menu_items "
                + "WHERE is_deleted = 0 AND status = 'Available' "
                + "ORDER BY category";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        }

        return categories;
    }
}