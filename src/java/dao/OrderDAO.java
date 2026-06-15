package dao;

import context.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Account;
import model.CartItem;
import model.Order;
import model.OrderDetail;
import model.TopProduct;
import util.CartUtil;

public class OrderDAO {

    public int placeOrder(Account account, Map<Integer, CartItem> cart) throws SQLException {
        if (cart == null || cart.isEmpty()) {
            throw new SQLException("Giỏ hàng đang trống.");
        }

        String orderSql = "INSERT INTO orders(account_id, total_amount, status) VALUES (?, ?, 'PENDING')";
        String stockSql = "SELECT stock FROM product_stock WHERE id = ?";
        String detailSql = "INSERT INTO order_detail(order_id, product_id, product_stock_id, size, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String updateStockSql = "UPDATE product_stock SET stock = stock - ? WHERE id = ? AND stock >= ?";

        double total = CartUtil.subtotal(cart);

        try (Connection conn = new DBContext().getConnection()) {
            conn.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, account.getId());
                    ps.setDouble(2, total);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tạo được mã đơn hàng.");
                        }
                        orderId = rs.getInt(1);
                    }
                }

                for (CartItem item : cart.values()) {
                    int currentStock = getCurrentStock(conn, stockSql, item.getProductStockId());
                    if (currentStock < item.getQuantity()) {
                        throw new SQLException("Size " + item.getSize() + " của sản phẩm "
                                + item.getProduct().getName() + " chỉ còn " + currentStock + " đôi.");
                    }

                    try (PreparedStatement ps = conn.prepareStatement(detailSql)) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, item.getProduct().getId());
                        ps.setInt(3, item.getProductStockId());
                        ps.setString(4, item.getSize());
                        ps.setInt(5, item.getQuantity());
                        ps.setDouble(6, item.getProduct().getPrice());
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = conn.prepareStatement(updateStockSql)) {
                        ps.setInt(1, item.getQuantity());
                        ps.setInt(2, item.getProductStockId());
                        ps.setInt(3, item.getQuantity());
                        int updated = ps.executeUpdate();
                        if (updated != 1) {
                            throw new SQLException("Không đủ tồn kho để đặt sản phẩm "
                                    + item.getProduct().getName() + " size " + item.getSize() + ".");
                        }
                    }
                }

                conn.commit();
                return orderId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private int getCurrentStock(Connection conn, String stockSql, int productStockId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(stockSql)) {
            ps.setInt(1, productStockId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Không tìm thấy size sản phẩm trong kho.");
                }
                return rs.getInt("stock");
            }
        }
    }

    public List<Order> findByAccount(int accountId) throws SQLException {
        List<Order> orders = find("WHERE o.account_id = ?", accountId);
        attachDetails(orders);
        return orders;
    }

    public List<Order> findAll() throws SQLException {
        List<Order> orders = find("", null);
        attachDetails(orders);
        return orders;
    }

    private List<Order> find(String condition, Integer accountId) throws SQLException {
        String sql = "SELECT o.id, o.account_id, a.full_name, o.total_amount, o.status, o.created_at "
                + "FROM orders o "
                + "JOIN account a ON a.id = o.account_id "
                + condition
                + " ORDER BY o.created_at DESC";

        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (accountId != null) {
                ps.setInt(1, accountId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> list = new ArrayList<Order>();
                while (rs.next()) {
                    list.add(new Order(
                            rs.getInt("id"),
                            rs.getInt("account_id"),
                            rs.getString("full_name"),
                            rs.getDouble("total_amount"),
                            rs.getString("status"),
                            rs.getTimestamp("created_at")
                    ));
                }
                return list;
            }
        }
    }

    private void attachDetails(List<Order> orders) throws SQLException {
        if (orders == null || orders.isEmpty()) {
            return;
        }
        Map<Integer, Order> orderMap = new LinkedHashMap<Integer, Order>();
        StringBuilder ids = new StringBuilder();
        for (Order order : orders) {
            orderMap.put(order.getId(), order);
            if (ids.length() > 0) {
                ids.append(',');
            }
            ids.append('?');
        }

        String sql = "SELECT d.id, d.order_id, d.product_id, d.product_stock_id, d.size, d.quantity, d.unit_price, "
                + "p.name AS product_name, p.image "
                + "FROM order_detail d "
                + "JOIN product p ON p.id = d.product_id "
                + "WHERE d.order_id IN (" + ids + ") "
                + "ORDER BY d.order_id DESC, d.id ASC";

        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int index = 1;
            for (Order order : orders) {
                ps.setInt(index++, order.getId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderDetail detail = new OrderDetail(
                            rs.getInt("id"),
                            rs.getInt("order_id"),
                            rs.getInt("product_id"),
                            rs.getInt("product_stock_id"),
                            rs.getString("product_name"),
                            rs.getString("image"),
                            rs.getString("size"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price")
                    );
                    Order order = orderMap.get(detail.getOrderId());
                    if (order != null) {
                        order.getDetails().add(detail);
                    }
                }
            }
        }
    }

    public int countOrders() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public double revenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status <> 'CANCELLED'";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    public List<TopProduct> topProducts() throws SQLException {
        String sql = "SELECT TOP 5 p.name + N' - Size ' + d.size AS name, "
                + "SUM(d.quantity) AS qty, "
                + "SUM(d.quantity * d.unit_price) AS revenue "
                + "FROM order_detail d "
                + "JOIN product p ON p.id = d.product_id "
                + "JOIN orders o ON o.id = d.order_id "
                + "WHERE o.status <> 'CANCELLED' "
                + "GROUP BY p.name, d.size "
                + "ORDER BY qty DESC";

        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<TopProduct> list = new ArrayList<TopProduct>();
            while (rs.next()) {
                list.add(new TopProduct(
                        rs.getString("name"),
                        rs.getInt("qty"),
                        rs.getDouble("revenue")
                ));
            }
            return list;
        }
    }
}
