package model;

public class CartItem {
    private Product product;
    private ProductStock productStock;
    private int quantity;

    public CartItem(Product product, ProductStock productStock, int quantity) {
        this.product = product;
        this.productStock = productStock;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public ProductStock getProductStock() { return productStock; }
    public int getQuantity() { return quantity; }

    public void setProduct(Product product) { this.product = product; }
    public void setProductStock(ProductStock productStock) { this.productStock = productStock; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getProductStockId() {
        return productStock == null ? 0 : productStock.getId();
    }

    public String getSize() {
        return productStock == null ? "" : productStock.getSize();
    }

    public int getStock() {
        return productStock == null ? 0 : productStock.getStock();
    }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}
