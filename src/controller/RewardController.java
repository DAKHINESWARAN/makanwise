package controller;

import model.Reward;
import util.Database;

import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class RewardController {

    private static final int DAILY_BONUS_POINTS = 10;

    public Reward getOrCreateReward(int userId) {
        String selectSql = "SELECT * FROM rewards WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Reward(
                        rs.getInt("reward_id"),
                        rs.getInt("user_id"),
                        rs.getInt("points"),
                        rs.getInt("streak"),
                        rs.getDate("last_date")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String insertSql = "INSERT INTO rewards (user_id, points, streak, last_date) VALUES (?, 0, 0, NULL)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Reward(keys.getInt(1), userId, 0, 0, null);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new Reward(0, userId, 0, 0, null);
    }

    public Reward evaluateDailyReward(int userId, double dailyLimit) {
        Reward reward = getOrCreateReward(userId);
        if (dailyLimit <= 0) {
            return reward;
        }

        LocalDate today = LocalDate.now();
        double todaySpent = getSpendingForDate(userId, today);

        if (todaySpent <= dailyLimit) {
            LocalDate lastDate = reward.getLastDate() != null ? reward.getLastDate().toLocalDate() : null;

            if (!today.equals(lastDate)) {
                int newPoints = reward.getPoints() + DAILY_BONUS_POINTS;
                int newStreak = (lastDate != null && lastDate.equals(today.minusDays(1)))
                        ? reward.getStreak() + 1
                        : 1;

                updateReward(userId, newPoints, newStreak, Date.valueOf(today));
                reward.setPoints(newPoints);
                reward.setStreak(newStreak);
                reward.setLastDate(Date.valueOf(today));
            }
        } else {
            if (reward.getStreak() != 0) {
                updateReward(userId, reward.getPoints(), 0, reward.getLastDate());
                reward.setStreak(0);
            }
        }

        return reward;
    }

    private void updateReward(int userId, int points, int streak, Date lastDate) {
        String sql = "UPDATE rewards SET points = ?, streak = ?, last_date = ? WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, points);
            ps.setInt(2, streak);
            if (lastDate != null) {
                ps.setDate(3, lastDate);
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setInt(4, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public double getSpendingForDate(int userId, LocalDate date) {
        String sql = "SELECT COALESCE(SUM(price), 0) AS total " +
                     "FROM meal_logs " +
                     "WHERE user_id = ? AND DATE(log_date) = ? AND is_deleted = 0";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public Map<LocalDate, Double> getLast7DaysSpending(int userId) {
        Map<LocalDate, Double> map = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            map.put(today.minusDays(i), 0.0);
        }

        String sql = "SELECT DATE(log_date) AS d, COALESCE(SUM(price), 0) AS total " +
                     "FROM meal_logs " +
                     "WHERE user_id = ? AND is_deleted = 0 AND DATE(log_date) >= ? " +
                     "GROUP BY DATE(log_date)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(today.minusDays(6)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate d = rs.getDate("d").toLocalDate();
                    if (map.containsKey(d)) {
                        map.put(d, rs.getDouble("total"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }
}