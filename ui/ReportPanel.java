package ui;

import dao.ProductDao;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Product;

public class ReportPanel extends JPanel {
    private final ProductDao dao = new ProductDao();
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "SKU", "Name", "Unit Price", "Stock Qty", "Reorder Level", "Value", "Status"}, 0
    );

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("Refresh");
        JButton btnExport = new JButton("Export CSV");
        btnRefresh.addActionListener(e -> loadReport());
        btnExport.addActionListener(e -> exportCsv());
        bottom.add(btnRefresh);
        bottom.add(btnExport);
        add(bottom, BorderLayout.SOUTH);
        loadReport();
    }

    public void loadReport() {
        model.setRowCount(0);
        try {
            List<Product> list = dao.findAll();
            for (Product p : list) {
                double value = p.getStockQty() * p.getUnitPrice();
                String status = p.isLowStock() ? "LOW STOCK" : "OK";
                model.addRow(new Object[]{
                    p.getId(), p.getSku(), p.getName(), p.getUnitPrice(),
                    p.getStockQty(), p.getReorderLevel(), value, status
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Report error: " + ex.getMessage());
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
            for (int c = 0; c < model.getColumnCount(); c++) {
                fw.write(csvValue(model.getColumnName(c)));
                if (c < model.getColumnCount() - 1) fw.write(",");
            }
            fw.write(System.lineSeparator());
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object value = model.getValueAt(r, c);
                    fw.write(csvValue(value == null ? "" : String.valueOf(value)));
                    if (c < model.getColumnCount() - 1) fw.write(",");
                }
                fw.write(System.lineSeparator());
            }
            JOptionPane.showMessageDialog(this, "CSV exported.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage());
        }
    }

    private String csvValue(String value) {
        if (value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}