package service;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InventoryService {
    public void recordStockTransaction(int productId, int userId, String type, int quantity, String remarks)
            throws SQLException {
        if (quantity <= 0) {
            throw new SQLException("Quantity must be greater than zero.");
        }

        boolean stockIn = "STOCK_IN".equalsIgnoreCase(type);
        if (!stockIn && !"STOCK_OUT".equalsIgnoreCase(type)) {
            throw new SQLException("Invalid transaction type.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            try {
                conn.setAutoCommit(false);

                int stockQty;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT stock_qty FROM products WHERE product_id=? FOR UPDATE")) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Product not found.");
                        }
                        stockQty = rs.getInt("stock_qty");
                    }
                }

                int newQty = stockIn ? stockQty + quantity : stockQty - quantity;
                if (newQty < 0) {
                    throw new SQLException("Insufficient stock.");
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE products SET stock_qty=? WHERE product_id=?")) {
                    ps.setInt(1, newQty);
                    ps.setInt(2, productId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO stock_transactions "
                        + "(product_id, user_id, tx_type, quantity, remarks) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, productId);
                    ps.setInt(2, userId);
                    ps.setString(3, stockIn ? "STOCK_IN" : "STOCK_OUT");
                    ps.setInt(4, quantity);
                    ps.setString(5, remarks);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        }
    }
}
