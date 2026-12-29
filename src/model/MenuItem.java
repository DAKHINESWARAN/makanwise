package model;

public class MenuItem {
    private int itemId;
    private int vendorId;
    private String name;
    private String category;
    private double price;
    private String status;
    private boolean isDeleted;

    public MenuItem() {
    }

    public MenuItem(int itemId, int vendorId, String name, String category, double price, String status, boolean isDeleted) {
        this.itemId = itemId;
        this.vendorId = vendorId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.status = status;
        this.isDeleted = isDeleted;
    }

    public MenuItem(int vendorId, String name, String category, double price, String status) {
        this.vendorId = vendorId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.status = status;
        this.isDeleted = false;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getVendorId() {
        return vendorId;
    }

    public void setVendorId(int vendorId) {
        this.vendorId = vendorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}
