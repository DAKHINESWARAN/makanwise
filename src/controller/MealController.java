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

        List<MenuItem> meals = new ArrayList<>();

        String sql = "SELECT * FROM menu_items "
                + "WHERE is_deleted = 0 "
                + "AND status = 'Available' "
                + "AND price <= ? "
                + "ORDER BY price ASC";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDouble(1, perMealLimit);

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
}