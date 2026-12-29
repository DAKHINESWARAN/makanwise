package model;

import java.time.LocalDate;
import java.math.BigDecimal;

public class MealLog {

    private int logId;
    private int userId;
    private int itemId;
    private String mealName;
    private BigDecimal price;
    private LocalDate mealDate;
    private boolean deleted;

    public MealLog(int logId, int userId, int itemId,
            String mealName, BigDecimal price,
            LocalDate mealDate, boolean deleted) {

        this.logId = logId;
        this.userId = userId;
        this.itemId = itemId;
        this.mealName = mealName;
        this.price = price;
        this.mealDate = mealDate;
        this.deleted = deleted;
    }

    public int getLogId() {
        return logId;
    }

    public int getUserId() {
        return userId;
    }

    public int getItemId() {
        return itemId;
    }

    public String getMealName() {
        return mealName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public LocalDate getMealDate() {
        return mealDate;
    }

    public boolean isDeleted() {
        return deleted;
    }
}