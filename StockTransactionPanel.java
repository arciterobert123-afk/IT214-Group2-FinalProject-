package ui;

import dao.*;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Product;
import service.InventoryService;

public class StockTransactionPanel extends JPanel {
    private final int currentUserId;
    private final ProductDao productDao = new ProductDao();
    private final StockTransactionDao txDao = new StockTransactionDao();
    private final InventoryService service = new InventoryService();

    private final JComboBox<Product> cmbProduct = new JComboBox<>();
    private final JComboBox<String> cmbType = new JComboBox<>(new String[]{"STOCK_IN", "STOCK_OUT"});
    private final JTextField txtQty = new JTextField(7);
    private final JTextField txtRemarks = new JTextField(18);
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"TX ID", "SKU", "Product", "Type", "Qty", "User", "Remarks", "Date"}, 0
    );

    public StockTransactionPanel(int currentUserId) {
        this.currentUserId = currentUserId;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Product:")); form.add(cmbProduct);
        form.add(new JLabel("Type:")); form.add(cmbType);
        form.add(new JLabel("Qty:")); form.add(txtQty);
        form.add(new JLabel("Remarks:")); form.add(txtRemarks);

        JButton btnSave = new JButton("Record Transaction");
        JButton btnRefresh = new JButton("Refresh");
        btnSave.addActionListener(e -> recordTx());
        btnRefresh.addActionListener(e -> reloadData());
        form.add(btnSave); form.add(btnRefresh);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        reloadData();
    }

    private void recordTx() {
        Product p = (Product) cmbProduct.getSelectedItem();
        if (p == null) return;
        try {
            int qty = Integer.parseInt(txtQty.getText().trim());
            String type = cmbType.getSelectedItem().toString();
            service.recordStockTransaction(p.getId(), currentUserId, type, qty, txtRemarks.getText().trim());
            txtQty.setText("");
            txtRemarks.setText("");
            JOptionPane.showMessageDialog(this, "Transaction recorded.");
            reloadData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid integer quantity.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Transaction failed: " + ex.getMessage());
        }
    }

    public void reloadData() {
        try {
            cmbProduct.removeAllItems();
            for (Product p : productDao.findAll()) cmbProduct.addItem(p);
            model.setRowCount(0);
            for (Object[] row : txDao.findHistoryRows()) model.addRow(row);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage());
        }
    }
}