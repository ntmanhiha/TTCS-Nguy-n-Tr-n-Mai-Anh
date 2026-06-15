package model;

public class ProductStock {
    private int id;
    private int productId;
    private String size;
    private int stock;

    public ProductStock() { }

    public ProductStock(int id, int productId, String size, int stock) {
        this.id = id;
        this.productId = productId;
        this.size = size;
        this.stock = stock;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public boolean isInStock() { return stock > 0; }
}
