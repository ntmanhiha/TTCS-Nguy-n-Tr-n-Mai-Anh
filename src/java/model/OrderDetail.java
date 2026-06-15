package model;

public class OrderDetail {
    private int id;
    private int orderId;
    private int productId;
    private int productStockId;
    private String productName;
    private String image;
    private String size;
    private int quantity;
    private double unitPrice;

    public OrderDetail(int id, int orderId, int productId, int productStockId,
                       String productName, String image, String size,
                       int quantity, double unitPrice) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.productStockId = productStockId;
        this.productName = productName;
        this.image = image;
        this.size = size;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public int getProductId() { return productId; }
    public int getProductStockId() { return productStockId; }
    public String getProductName() { return productName; }
    public String getImage() { return image; }
    public String getSize() { return size; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getSubtotal() { return unitPrice * quantity; }
}
