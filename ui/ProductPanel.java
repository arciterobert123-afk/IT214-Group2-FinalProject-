package ui;

import dao.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;

public class ProductPanel extends JPanel {
    private final ProductDao productDao = new ProductDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final SupplierDao supplierDao = new SupplierDao();

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "SKU", "Name", "Cat ID", "Sup ID", "Price", "Stock", "Reorder"}, 0
    );
    private final JTable table = new JTable(model);

    private final JTextField txtSku = new JTextField(10);
    private final JTextField txtName = new JTextField(14);
    private final JComboBox<Category> cmbCategory = new JComboBox<>();
    private final JComboBox<Supplier> cmbSupplier = new JComboBox<>();
    private final JTextField txtPrice = new JTextField(8);
    private final JTextField txtInitialStock = new JTextField(6);
    private final JTextField txtReorder = new JTextField(6);
    private int selectedId = -1;

    public ProductPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("SKU:")); form.add(txtSku);
        form.add(new JLabel("Name:")); form.add(txtName);
        form.add(new JLabel("Category:")); form.add(cmbCategory);
        form.add(new JLabel("Supplier:")); form.add(cmbSupplier);
        form.add(new JLabel("Price:")); form.add(txtPrice);
        form.add(new JLabel("Init Stock:")); form.add(txtInitialStock);
        form.add(new JLabel("Reorder:")); form.add(txtReorder);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");

        btnAdd.addActionListener(e -> saveProduct(false));
        btnUpdate.addActionListener(e -> saveProduct(true));
        btnDelete.addActionListener(e -> deleteProduct());
        btnRefresh.addActionListener(e -> reloadAll());

        form.add(btnAdd); form.add(btnUpdate); form.add(btnDelete); form.add(btnRefresh);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtSku.setText(model.getValueAt(row, 1).toString());
                txtName.setText(model.getValueAt(row, 2).toString());
                txtPrice.setText(model.getValueAt(row, 5).toString());
                txtReorder.setText(model.getValueAt(row, 7).toString());
            }
        });

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        reloadAll();
    }

    private void saveProduct(boolean isUpdate) {
        Category cat = (Category) cmbCategory.getSelectedItem();
        Supplier sup = (Supplier) cmbSupplier.getSelectedItem();
        if (cat == null || sup == null || txtSku.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete SKU, Name, Category, and Supplier.");
            return;
        }
        try {
            double price = Double.parseDouble(txtPrice.getText().trim());
            int reorder = Integer.parseInt(txtReorder.getText().trim());
            Product p = new Product();
            p.setSku(txtSku.getText().trim());
            p.setName(txtName.getText().trim());
            p.setCategoryId(cat.getId());
            p.setSupplierId(sup.getId());
            p.setUnitPrice(price);
            p.setReorderLevel(reorder);

            if (isUpdate) {
                if (selectedId <= 0) { JOptionPane.showMessageDialog(this, "Select a row."); return; }
                p.setId(selectedId);
                productDao.update(p);
            } else {
                int initStock = Integer.parseInt(txtInitialStock.getText().trim());
                p.setStockQty(initStock);
                productDao.insert(p);
            }
            selectedId = -1;
            loadProducts();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format in Price/Stock/Reorder.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void deleteProduct() {
        if (selectedId <= 0) return;
        try {
            productDao.delete(selectedId);
            selectedId = -1;
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Cannot delete (has transactions): " + ex.getMessage());
        }
    }

    public void reloadAll() {
        try {
            cmbCategory.removeAllItems();
            for (Category c : categoryDao.findAll()) cmbCategory.addItem(c);
            cmbSupplier.removeAllItems();
            for (Supplier s : supplierDao.findAll()) cmbSupplier.addItem(s);
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage());
        }
    }

    private void loadProducts() throws SQLException {
        model.setRowCount(0);
        List<Product> list = productDao.findAll();
        for (Product p : list) {
            model.addRow(new Object[]{
                p.getId(), p.getSku(), p.getName(), p.getCategoryId(), p.getSupplierId(),
                p.getUnitPrice(), p.getStockQty(), p.getReorderLevel()
            });
        }
    }
}