package model;

import java.sql.Date;

public class Reward {
    private int rewardId;
    private int userId;
    private int points;
    private int streak;
    private Date lastDate;

    public Reward() {}

    public Reward(int rewardId, int userId, int points, int streak, Date lastDate) {
        this.rewardId = rewardId;
        this.userId = userId;
        this.points = points;
        this.streak = streak;
        this.lastDate = lastDate;
    }

    public int getRewardId() { return rewardId; }
    public void setRewardId(int rewardId) { this.rewardId = rewardId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public Date getLastDate() { return lastDate; }
    public void setLastDate(Date lastDate) { this.lastDate = lastDate; }
}