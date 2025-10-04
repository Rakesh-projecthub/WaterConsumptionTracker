package watertracker;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Login extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnBack;

    public Login() {
        setTitle("Login - Water Tracker");
        setSize(380,200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JLabel lblUsername = new JLabel("Username:");
        JLabel lblPassword = new JLabel("Password:");

        txtUsername = new JTextField(18);
        txtPassword = new JPasswordField(18);

        btnLogin = new JButton("Login");
        btnBack = new JButton("Back");

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.anchor = GridBagConstraints.LINE_END;

        c.gridx = 0; c.gridy = 0; panel.add(lblUsername, c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; panel.add(txtUsername, c);

        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.LINE_END; panel.add(lblPassword, c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; panel.add(txtPassword, c);

        c.gridx = 0; c.gridy = 2; panel.add(btnLogin, c);
        c.gridx = 1; panel.add(btnBack, c);

        add(panel);

        btnLogin.addActionListener(e -> login());
        btnBack.addActionListener(e -> {
            new Register().setVisible(true);
            dispose();
        });
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.");
            return;
        }

        String sql = "SELECT id, password FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                String storedHash = rs.getString("password");
                String providedHash = Utils.hashPassword(password);
                if (storedHash.equals(providedHash)) {
                    int userId = rs.getInt("id");
                    new Home(userId, username).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect password.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Account not found. Redirecting to registration.");
                new Register().setVisible(true);
                dispose();
            }
        } catch (ClassNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Driver not found. Add MySQL Connector/J.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }
}
