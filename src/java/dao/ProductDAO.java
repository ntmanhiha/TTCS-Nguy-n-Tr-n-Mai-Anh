package dao;

import context.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Category;
import model.Product;
import model.ProductStock;

public class ProductDAO {

    public List<Product> findProducts(String keyword, Integer categoryId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, c.name AS category_name "
                + "FROM product p "
                + "JOIN category c ON c.id = p.category_id "
                + "WHERE p.active = 1");
        List<Object> args = new ArrayList<Object>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (p.name LIKE ? OR p.title LIKE ?)");
            args.add("%" + keyword.trim() + "%");
            args.add("%" + keyword.trim() + "%");
        }

        if (categoryId != null) {
            sql.append(" AND p.category_id = ?");
            args.add(categoryId);
        }

        sql.append(" ORDER BY p.id DESC");

        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindArgs(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<Product>();
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
                return list;
            }
        }
    }

    public List<Product> findLatest(int limit) throws SQLException {
        String sql = "SELECT TOP (?) p.*, c.name AS category_name "
                + "FROM product p "
                + "JOIN category c ON c.id = p.category_id "
                + "WHERE p.active = 1 "
                + "ORDER BY p.id DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<Product>();
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
                return list;
            }
        }
    }

    public Product findById(int id) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name "
                + "FROM product p "
                + "JOIN category c ON c.id = p.category_id "
                + "WHERE p.id = ? AND p.active = 1";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProduct(rs) : null;
            }
        }
    }

    public Product findByIdForAdmin(int id) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name "
                + "FROM product p "
                + "JOIN category c ON c.id = p.category_id "
                + "WHERE p.id = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProduct(rs) : null;
            }
        }
    }

    public ProductStock findProductStockById(int productStockId) throws SQLException {
        String sql = "SELECT id, product_id, size, stock FROM product_stock WHERE id = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productStockId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProductStock(rs) : null;
            }
        }
    }

    public List<ProductStock> findProductStocksByProductId(int productId) throws SQLException {
        String sql = "SELECT id, product_id, size, stock "
                + "FROM product_stock "
                + "WHERE product_id = ? "
                + "ORDER BY TRY_CONVERT(INT, size), size";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                List<ProductStock> list = new ArrayList<ProductStock>();
                while (rs.next()) {
                    list.add(mapProductStock(rs));
                }
                return list;
            }
        }
    }

    public List<Category> findCategories() throws SQLException {
        String sql = "SELECT id, name FROM category ORDER BY name";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Category> list = new ArrayList<Category>();
            while (rs.next()) {
                list.add(new Category(rs.getInt("id"), rs.getString("name")));
            }
            return list;
        }
    }

    public List<Product> findAllForAdmin() throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name "
                + "FROM product p "
                + "JOIN category c ON c.id = p.category_id "
                + "ORDER BY p.id DESC";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Product> list = new ArrayList<Product>();
            while (rs.next()) {
                list.add(mapProduct(rs));
            }
            return list;
        }
    }

    public int insert(Product p, String[] sizes, String[] stocks) throws SQLException {
        String sql = "INSERT INTO product(name, image, price, title, description, category_id, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, 1)";
        try (Connection conn = new DBContext().getConnection()) {
            conn.setAutoCommit(false);
            try {
                int productId;
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    bindProductWrite(ps, p);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tạo được mã sản phẩm.");
                        }
                        productId = rs.getInt(1);
                    }
                }
                saveProductStocks(conn, productId, sizes, stocks, true);
                conn.commit();
                return productId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void update(Product p, String[] sizes, String[] stocks) throws SQLException {
        String sql = "UPDATE product SET name = ?, image = ?, price = ?, title = ?, description = ?, category_id = ? WHERE id = ?";
        try (Connection conn = new DBContext().getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    bindProductWrite(ps, p);
                    ps.setInt(7, p.getId());
                    ps.executeUpdate();
                }
                saveProductStocks(conn, p.getId(), sizes, stocks, false);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void setActive(int id, boolean active) throws SQLException {
        String sql = "UPDATE product SET active = ? WHERE id = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public int countActive() throws SQLException {
        String sql = "SELECT COUNT(*) FROM product WHERE active = 1";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int totalStock(int productId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(stock), 0) FROM product_stock WHERE product_id = ?";
        try (Connection conn = new DBContext().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void saveProductStocks(Connection conn, int productId, String[] sizes, String[] stocks, boolean requireAtLeastOne) throws SQLException {
        if (sizes == null || stocks == null) {
            if (requireAtLeastOne) {
                throw new SQLException("Sản phẩm phải có ít nhất một kích cỡ.");
            }
            return;
        }

        int saved = 0;
        int length = Math.min(sizes.length, stocks.length);
        for (int i = 0; i < length; i++) {
            String size = sizes[i] == null ? "" : sizes[i].trim();
            String stockText = stocks[i] == null ? "0" : stocks[i].trim();
            if (size.isEmpty()) {
                continue;
            }

            int stock;
            try {
                stock = stockText.isEmpty() ? 0 : Integer.parseInt(stockText);
            } catch (NumberFormatException e) {
                throw new SQLException("Tồn kho của size " + size + " không hợp lệ.");
            }
            if (stock < 0) {
                throw new SQLException("Tồn kho không được âm.");
            }

            Integer productStockId = findProductStockIdBySize(conn, productId, size);
            if (productStockId == null) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO product_stock(product_id, size, stock) VALUES (?, ?, ?)")) {
                    ps.setInt(1, productId);
                    ps.setString(2, size);
                    ps.setInt(3, stock);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE product_stock SET stock = ? WHERE id = ?")) {
                    ps.setInt(1, stock);
                    ps.setInt(2, productStockId);
                    ps.executeUpdate();
                }
            }
            saved++;
        }

        if (requireAtLeastOne && saved == 0) {
            throw new SQLException("Sản phẩm phải có ít nhất một kích cỡ.");
        }
    }

    private Integer findProductStockIdBySize(Connection conn, int productId, String size) throws SQLException {
        String sql = "SELECT id FROM product_stock WHERE product_id = ? AND size = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setString(2, size);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : null;
            }
        }
    }

    private void bindArgs(PreparedStatement ps, List<Object> args) throws SQLException {
        for (int i = 0; i < args.size(); i++) {
            ps.setObject(i + 1, args.get(i));
        }
    }

    private void bindProductWrite(PreparedStatement ps, Product p) throws SQLException {
        ps.setString(1, p.getName());
        ps.setString(2, p.getImage());
        ps.setDouble(3, p.getPrice());
        ps.setString(4, p.getTitle());
        ps.setString(5, p.getDescription());
        ps.setInt(6, p.getCategoryId());
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("image"),
                rs.getDouble("price"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getInt("category_id"),
                rs.getString("category_name"),
                rs.getBoolean("active")
        );
    }

    private ProductStock mapProductStock(ResultSet rs) throws SQLException {
        return new ProductStock(
                rs.getInt("id"),
                rs.getInt("product_id"),
                rs.getString("size"),
                rs.getInt("stock")
        );
    }
}
