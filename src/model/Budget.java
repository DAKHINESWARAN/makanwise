package model;

import java.time.LocalDate;

public class Budget {
	private int id;
	private int userId;
	private double weeklyAmount;
	private LocalDate weekStartDate;
	
	public Budget(int id, int userId, double weeklyAmount, LocalDate weekStartDate) {
		this.id = id;
		this.userId = userId;
		this.weeklyAmount = weeklyAmount;
		this.weekStartDate = weekStartDate;
	}
	
	public void setId(int id) {
		this.id = id;
	}
	
	public int getId() {
		return id;
	}
	
	public void setUserId(int userId) {
		this.userId = userId;
	}
	
	public int getUserId() {
		return userId;
	}
	
	public void setWeeklyAmount(double weeklyAmount) {
		this.weeklyAmount = weeklyAmount;
	}
	
	public double getWeeklyAmount() {
		return weeklyAmount;
	}
	
	public void setWeekStartDate(LocalDate weekStartDate) {
		this.weekStartDate = weekStartDate;
	}
	
	public LocalDate getWeekStartDate() {
		return weekStartDate;
	}

}