package ui;

import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);

    public LoginFrame() {
        setTitle("Inventory System - Login (Local/Mock Mode)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(360, 200);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        panel.add(txtUsername);
        panel.add(new JLabel("Password:"));
        panel.add(txtPassword);

        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> handleLogin());
        panel.add(new JLabel());
        panel.add(btnLogin);

        add(panel);
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password.");
            return;
        }

        // Quick local check for UI testing; replace with DB/hash auth for final defense
        if ("admin".equals(user) && "1234".equals(pass)) {
            JFrame frame = new JFrame("Inventory Dashboard (Mock Mode)");
            frame.setDefaultCloseOperation(EXIT_ON_CLOSE);
            frame.setSize(960, 600);
            frame.setLocationRelativeTo(null);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Reports", new ReportPanel());
            tabs.addTab("Products", new ProductPanel());
            tabs.addTab("Categories", new CategoryPanel());
            tabs.addTab("Suppliers", new SupplierPanel());
            tabs.addTab("Stock Transactions", new StockTransactionPanel(1));

            frame.add(tabs);
            frame.setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid login. Use admin / 1234.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}