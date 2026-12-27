package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.MenuItem;
import util.Database;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.Date;
import model.Budget;
import model.MealLog;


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
    
    public boolean logMeal(int userId, int itemId, String mealName,
            BigDecimal price, LocalDate mealDate) throws SQLException {

        String sql = "INSERT INTO meal_logs "
                + "(user_id, item_id, meal_name, price, meal_date) "
                + "SELECT ?, item_id, name, price, ? FROM menu_items "
                + "WHERE item_id = ? AND is_deleted = 0 "
                + "AND status = 'Available' "
                + "AND name = ? AND price = ?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(mealDate));
            ps.setInt(3, itemId);
            ps.setString(4, mealName);
            ps.setBigDecimal(5, price);

            return ps.executeUpdate() > 0;
        }
    }
    
    public BigDecimal getSpentBetween(int userId, LocalDate startDate,
            LocalDate endDate) throws SQLException {

        String sql = "SELECT COALESCE(SUM(price), 0) AS total "
                + "FROM meal_logs "
                + "WHERE user_id = ? AND is_deleted = 0 "
                + "AND meal_date BETWEEN ? AND ?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(startDate));
            ps.setDate(3, Date.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }

        return BigDecimal.ZERO;
    }
    
    public BigDecimal getDailyRemaining(Budget budget)
            throws SQLException {

        BigDecimal dailyLimit = BigDecimal.valueOf(
                budget.getWeeklyAmount()).divide(
                BigDecimal.valueOf(7), 2,
                java.math.RoundingMode.DOWN);

        LocalDate today = LocalDate.now();

        return dailyLimit.subtract(
                getSpentBetween(budget.getUserId(), today, today));
    }

    public BigDecimal getWeeklyRemaining(Budget budget)
            throws SQLException {

        LocalDate start = budget.getWeekStartDate();
        LocalDate end = start.plusDays(6);

        return BigDecimal.valueOf(budget.getWeeklyAmount())
                .subtract(getSpentBetween(
                        budget.getUserId(), start, end));
    }

    public BigDecimal getAffordableMealLimit(Budget budget,
            BigDecimal dailyRemaining, BigDecimal weeklyRemaining) {

        BigDecimal mealLimit = BigDecimal.valueOf(
                budget.getWeeklyAmount()).divide(
                BigDecimal.valueOf(21), 2,
                java.math.RoundingMode.DOWN);

        return mealLimit.min(dailyRemaining)
                .min(weeklyRemaining).max(BigDecimal.ZERO);
    }
    
    public List<MealLog> getMealLogs(int userId) throws SQLException {

        List<MealLog> logs = new ArrayList<>();

        String sql = "SELECT * FROM meal_logs "
                + "WHERE user_id = ? AND is_deleted = 0 "
                + "ORDER BY meal_date DESC, log_id DESC";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    MealLog log = new MealLog(
                            rs.getInt("log_id"),
                            rs.getInt("user_id"),
                            rs.getInt("item_id"),
                            rs.getString("meal_name"),
                            rs.getBigDecimal("price"),
                            rs.getDate("meal_date").toLocalDate(),
                            rs.getBoolean("is_deleted")
                    );

                    logs.add(log);
                }
            }
        }

        return logs;
    }
    
    public boolean updateMealLog(int userId, int logId,
            BigDecimal price, LocalDate mealDate) throws SQLException {

        String sql = "UPDATE meal_logs "
                + "SET price = ?, meal_date = ? "
                + "WHERE log_id = ? AND user_id = ? "
                + "AND is_deleted = 0";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setBigDecimal(1, price);
            ps.setDate(2, Date.valueOf(mealDate));
            ps.setInt(3, logId);
            ps.setInt(4, userId);

            return ps.executeUpdate() > 0;
        }
    }
    
    public boolean deleteMealLog(int userId, int logId)
            throws SQLException {

        String sql = "UPDATE meal_logs SET is_deleted = 1 "
                + "WHERE log_id = ? AND user_id = ? "
                + "AND is_deleted = 0";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, logId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }
}