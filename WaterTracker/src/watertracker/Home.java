package watertracker;

import javax.swing.*;
import java.awt.*;

public class Home extends JFrame {
    private int userId;
    private String username;

    public Home(int userId, String username) {
        this.userId = userId;
        this.username = username;
        setTitle("Home - Water Tracker (" + username + ")");
        setSize(360,200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JButton btnCheck = new JButton("Check Usage");
        JButton btnAdd = new JButton("Add Usage");
        JButton btnLogout = new JButton("Logout");

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3,1,8,8));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        panel.add(btnCheck);
        panel.add(btnAdd);
        panel.add(btnLogout);

        add(panel);

        btnCheck.addActionListener(e -> {
            new CheckUsage(userId, username).setVisible(true);
            dispose();
        });

        btnAdd.addActionListener(e -> {
            new AddUsage(userId, username).setVisible(true);
            dispose();
        });

        btnLogout.addActionListener(e -> {
            new Login().setVisible(true);
            dispose();
        });
    }
}
