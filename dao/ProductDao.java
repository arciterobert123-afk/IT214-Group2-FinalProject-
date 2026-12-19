package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Product;

public class ProductDao implements CrudDao<Product> {
    @Override
    public boolean insert(Product p) throws SQLException {
        String sql = "INSERT INTO products (sku, name, category_id, supplier_id, unit_price, stock_qty, reorder_level) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getSku());
            ps.setString(2, p.getName());
            ps.setInt(3, p.getCategoryId());
            ps.setInt(4, p.getSupplierId());
            ps.setDouble(5, p.getUnitPrice());
            ps.setInt(6, p.getStockQty());
            ps.setInt(7, p.getReorderLevel());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Product p) throws SQLException {
        String sql = "UPDATE products SET sku=?, name=?, category_id=?, supplier_id=?, unit_price=?, reorder_level=? "
                   + "WHERE product_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getSku());
            ps.setString(2, p.getName());
            ps.setInt(3, p.getCategoryId());
            ps.setInt(4, p.getSupplierId());
            ps.setDouble(5, p.getUnitPrice());
            ps.setInt(6, p.getReorderLevel());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("product_id"));
                p.setSku(rs.getString("sku"));
                p.setName(rs.getString("name"));
                p.setCategoryId(rs.getInt("category_id"));
                p.setSupplierId(rs.getInt("supplier_id"));
                p.setUnitPrice(rs.getDouble("unit_price"));
                p.setStockQty(rs.getInt("stock_qty"));
                p.setReorderLevel(rs.getInt("reorder_level"));
                list.add(p);
            }
        }
        return list;
    }
}
