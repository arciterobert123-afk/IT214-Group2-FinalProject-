package ui;

import dao.CategoryDao;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Category;

public class CategoryPanel extends JPanel {
    private final CategoryDao dao = new CategoryDao();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Description"}, 0);
    private final JTable table = new JTable(model);
    private final JTextField txtName = new JTextField(16);
    private final JTextField txtDesc = new JTextField(24);
    private int selectedId = -1;

    public CategoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Description:"));
        form.add(txtDesc);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> saveCategory(false));
        btnUpdate.addActionListener(e -> saveCategory(true));
        btnDelete.addActionListener(e -> deleteCategory());
        btnClear.addActionListener(e -> clearForm());

        form.add(btnAdd);
        form.add(btnUpdate);
        form.add(btnDelete);
        form.add(btnClear);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                Object desc = model.getValueAt(row, 2);
                txtDesc.setText(desc == null ? "" : desc.toString());
            }
        });

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadData();
    }

    private void saveCategory(boolean isUpdate) {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category name is required.");
            return;
        }
        Category c = new Category();
        c.setName(name);
        c.setDescription(txtDesc.getText().trim());
        try {
            boolean ok = isUpdate ? (selectedId > 0 && (c.setIdAndReturn(selectedId))) : dao.insert(c);
            if (!isUpdate) {
                JOptionPane.showMessageDialog(this, ok ? "Category added." : "Failed to add.");
            } else if (selectedId <= 0) {
                JOptionPane.showMessageDialog(this, "Select a row to update.");
                return;
            } else {
                JOptionPane.showMessageDialog(this, dao.update(c) ? "Category updated." : "Failed to update.");
            }
            clearForm();
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void deleteCategory() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Select a row to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this category?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(selectedId);
            clearForm();
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Cannot delete (may be used by products): " + ex.getMessage());
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtName.setText("");
        txtDesc.setText("");
        table.clearSelection();
    }

    public void loadData() {
        model.setRowCount(0);
        try {
            List<Category> list = dao.findAll();
            for (Category c : list) {
                model.addRow(new Object[]{c.getId(), c.getName(), c.getDescription()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage());
        }
    }
}