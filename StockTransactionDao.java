package dao;

import config.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockTransactionDao {
    public List<Object[]> findHistoryRows() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT t.transaction_id, p.sku, p.name, t.tx_type, t.quantity, u.username, t.remarks, t.created_at "
                   + "FROM stock_transactions t "
                   + "JOIN products p ON t.product_id = p.product_id "
                   + "JOIN users u ON t.user_id = u.user_id "
                   + "ORDER BY t.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getInt("transaction_id"),
                    rs.getString("sku"),
                    rs.getString("name"),
                    rs.getString("tx_type"),
                    rs.getInt("quantity"),
                    rs.getString("username"),
                    rs.getString("remarks"),
                    rs.getTimestamp("created_at")
                });
            }
        }
        return rows;
    }
}