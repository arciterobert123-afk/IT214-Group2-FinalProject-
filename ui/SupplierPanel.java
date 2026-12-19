package ui;

import dao.SupplierDao;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Supplier;

public class SupplierPanel extends JPanel {
    private final SupplierDao dao = new SupplierDao();
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Name", "Contact", "Phone", "Address"}, 0
    );
    private final JTable table = new JTable(model);
    private final JTextField txtName = new JTextField(14);
    private final JTextField txtContact = new JTextField(12);
    private final JTextField txtPhone = new JTextField(11);
    private final JTextField txtAddress = new JTextField(16);
    private int selectedId = -1;

    public SupplierPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Name:")); form.add(txtName);
        form.add(new JLabel("Contact:")); form.add(txtContact);
        form.add(new JLabel("Phone:")); form.add(txtPhone);
        form.add(new JLabel("Address:")); form.add(txtAddress);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        btnAdd.addActionListener(e -> saveSupplier(false));
        btnUpdate.addActionListener(e -> saveSupplier(true));
        btnDelete.addActionListener(e -> deleteSupplier());
        form.add(btnAdd); form.add(btnUpdate); form.add(btnDelete);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtName.setText(val(row, 1));
                txtContact.setText(val(row, 2));
                txtPhone.setText(val(row, 3));
                txtAddress.setText(val(row, 4));
            }
        });

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadData();
    }

    private String val(int row, int col) {
        Object o = model.getValueAt(row, col);
        return o == null ? "" : o.toString();
    }

    private void saveSupplier(boolean isUpdate) {
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier name is required.");
            return;
        }
        Supplier s = new Supplier();
        s.setName(txtName.getText().trim());
        s.setContactPerson(txtContact.getText().trim());
        s.setPhone(txtPhone.getText().trim());
        s.setAddress(txtAddress.getText().trim());
        try {
            if (isUpdate) {
                if (selectedId <= 0) { JOptionPane.showMessageDialog(this, "Select a row."); return; }
                s.setId(selectedId);
                dao.update(s);
            } else {
                dao.insert(s);
            }
            selectedId = -1;
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void deleteSupplier() {
        if (selectedId <= 0) return;
        try {
            dao.delete(selectedId);
            selectedId = -1;
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Cannot delete: " + ex.getMessage());
        }
    }

    public void loadData() {
        model.setRowCount(0);
        try {
            List<Supplier> list = dao.findAll();
            for (Supplier s : list) {
                model.addRow(new Object[]{s.getId(), s.getName(), s.getContactPerson(), s.getPhone(), s.getAddress()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage());
        }
    }
}