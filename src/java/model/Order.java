package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private int id;
    private int accountId;
    private String customerName;
    private double totalAmount;
    private String status;
    private Timestamp createdAt;
    private List<OrderDetail> details = new ArrayList<OrderDetail>();

    public Order(int id, int accountId, String customerName,
                 double totalAmount, String status, Timestamp createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getAccountId() { return accountId; }
    public String getCustomerName() { return customerName; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public List<OrderDetail> getDetails() { return details; }
    public void setDetails(List<OrderDetail> details) { this.details = details; }
}
