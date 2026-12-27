package controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import model.Budget;
import util.Database;

public class BudgetController {
	
	//each week gets its own budget (monday)
	private LocalDate thisWeekStart() {
		return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
	}

	//insert a new budget or update the budget if that week already have one
	public boolean saveBudget(int userId, double weeklyAmount) {
		String sql;
		if (getCurrentBudget(userId) == null) {
			sql = "INSERT INTO budgets (weekly_amount, user_id, week_start_date) VALUES (?,?, ?)";
		}
		else {
			sql = "UPDATE budgets SET weekly_amount = ? WHERE user_id = ? AND week_start_date = ?";
		}
		
		try (Connection c = Database.getConnection();
				java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setDouble(1,  weeklyAmount);
			ps.setInt(2,  userId);
			ps.setDate(3,  Date.valueOf(thisWeekStart()));
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	// get the current week budget and if student hasn't set one it will be null
	public Budget getCurrentBudget(int userId) {
		String sql = "SELECT id, user_id, weekly_amount, week_start_date FROM budgets WHERE user_id = ? AND week_start_date = ?";
		
		try (Connection c = Database.getConnection();
			 PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ps.setDate(2,  Date.valueOf(thisWeekStart()));
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return new Budget(rs.getInt("id"), rs.getInt("user_id"),
						rs.getDouble("weekly_amount"),
						rs.getDate("week_start_date").toLocalDate());
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public double calculateDailyLimit(double weeklyAmount) {
		return weeklyAmount / 7;
	}
	
	public double calculatePerMealLimit(double weeklyAmount) {
		return calculateDailyLimit(weeklyAmount) / 3;
	}
	
	//calculate how many days the money will last
	public double calculateLeftoverDays(double moneyLeft, double avgSpentPerDay) {
		return moneyLeft / avgSpentPerDay;
	}
}
