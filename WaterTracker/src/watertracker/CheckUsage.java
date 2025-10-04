package watertracker;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class CheckUsage extends JFrame {
    private int userId;
    private String username;
    private JLabel lblWashing, lblBathing, lblPlants, lblUtensils;

    public CheckUsage(int userId, String username) {
        this.userId = userId;
        this.username = username;
        setTitle("Check Usage - " + username);
        setSize(420,260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
        loadLatestUsage();
    }

    private void initComponents() {
        lblWashing = new JLabel("Washing Machine (L): -");
        lblBathing = new JLabel("Bathing (L): -");
        lblPlants = new JLabel("Plants (L): -");
        lblUtensils = new JLabel("Utensils (L): -");

        JButton btnBack = new JButton("Back");

        JPanel panel = new JPanel(new GridLayout(5,1,8,8));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        panel.add(lblWashing);
        panel.add(lblBathing);
        panel.add(lblPlants);
        panel.add(lblUtensils);
        panel.add(btnBack);

        add(panel);

        btnBack.addActionListener(e -> {
            new Home(userId, username).setVisible(true);
            dispose();
        });
    }

    private void loadLatestUsage() {
        String sql = "SELECT washing_machine, bathing, plants, utensils FROM usages WHERE user_id = ? ORDER BY entry_date DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                lblWashing.setText("Washing Machine (L): " + rs.getDouble("washing_machine"));
                lblBathing.setText("Bathing (L): " + rs.getDouble("bathing"));
                lblPlants.setText("Plants (L): " + rs.getDouble("plants"));
                lblUtensils.setText("Utensils (L): " + rs.getDouble("utensils"));
            } else {
                lblWashing.setText("No usage data found. Add usage first.");
                lblBathing.setText("");
                lblPlants.setText("");
                lblUtensils.setText("");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading usage: " + ex.getMessage());
        }
    }
}
