package watertracker;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Register extends JFrame {
    private JTextField txtName, txtUsername;
    private JPasswordField txtPassword;
    private JButton btnSignUp, btnAlready;

    public Register() {
        setTitle("Register - Water Tracker");
        setSize(420,260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JLabel lblName = new JLabel("Name:");
        JLabel lblUsername = new JLabel("Username:");
        JLabel lblPassword = new JLabel("Password:");

        txtName = new JTextField(20);
        txtUsername = new JTextField(20);
        txtPassword = new JPasswordField(20);

        btnSignUp = new JButton("Sign Up");
        btnAlready = new JButton("Already have account?");

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.anchor = GridBagConstraints.LINE_END;

        c.gridx = 0; c.gridy = 0; panel.add(lblName, c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; panel.add(txtName, c);

        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.LINE_END; panel.add(lblUsername, c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; panel.add(txtUsername, c);

        c.gridx = 0; c.gridy = 2; c.anchor = GridBagConstraints.LINE_END; panel.add(lblPassword, c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; panel.add(txtPassword, c);

        c.gridx = 0; c.gridy = 3; panel.add(btnSignUp, c);
        c.gridx = 1; panel.add(btnAlready, c);

        add(panel);

        btnSignUp.addActionListener(e -> signUp());
        btnAlready.addActionListener(e -> {
            new Login().setVisible(true);
            dispose();
        });
    }

    private void signUp() {
        String name = txtName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        String hashed = Utils.hashPassword(password);
        String sql = "INSERT INTO users(name, username, password) VALUES(?,?,?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, username);
            pst.setString(3, hashed);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Account created successfully. Please login.");
            new Login().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            // duplicate username or other sql error
            if (ex.getMessage().toLowerCase().contains("duplicate") || ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Username already exists. Choose another.");
            } else {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            }
        } catch (ClassNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Driver not found. Add MySQL Connector/J to project.");
        }
    }
}
