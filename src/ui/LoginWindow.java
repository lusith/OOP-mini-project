package ui;

import model.user.User;
import repository.UserRepository;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class LoginWindow extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnSignUp; // --- NEW: Declared the Sign Up button ---
    
    private List<User> users;

    public LoginWindow() {
        this(new UserRepository().loadUsers());
    }

    public LoginWindow(List<User> loadedUsers) {
        this.users = loadedUsers;

        setTitle("Rajarata Digital Bank - Login");
        setSize(820, 560); // Slightly increased height to fit the second button beautifully
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        setLocationRelativeTo(null); 
        
        // --- Main Window Background Color ---
        getContentPane().setBackground(new Color(240, 244, 248));
        setLayout(new GridBagLayout()); 

        // --- The White "Card" Panel ---
        JPanel cardPanel = new JPanel(new BorderLayout(0, 24));
        cardPanel.setBackground(Color.WHITE); 
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 220), 1, true),
            BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        cardPanel.setPreferredSize(new Dimension(500, 480)); // Taller card to fit the new button

        // Form Panel 
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // --- Styled Labels and Text Fields ---
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblUsername.setForeground(new Color(70, 70, 70)); 
        
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        txtUsername.setPreferredSize(new Dimension(380, 45));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblPassword.setForeground(new Color(70, 70, 70));
        
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        txtPassword.setPreferredSize(new Dimension(380, 45));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        // --- Primary Action Button (Login) ---
        btnLogin = new JButton("Secure Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnLogin.setPreferredSize(new Dimension(380, 50));
        btnLogin.setBackground(new Color(41, 128, 185)); // Bank Blue
        btnLogin.setForeground(Color.WHITE); 
        btnLogin.setFocusPainted(false); 
        btnLogin.setBorderPainted(false); 
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR)); 

        // --- NEW: Secondary Action Button (Sign Up) ---
        btnSignUp = new JButton("Create New Account");
        btnSignUp.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnSignUp.setPreferredSize(new Dimension(380, 50));
        btnSignUp.setBackground(new Color(149, 165, 166)); // Professional Gray
        btnSignUp.setForeground(Color.WHITE); 
        btnSignUp.setFocusPainted(false); 
        btnSignUp.setBorderPainted(false); 
        btnSignUp.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add components to form panel with precise spacing
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        formPanel.add(lblUsername, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        formPanel.add(lblPassword, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 30, 0); 
        formPanel.add(txtPassword, gbc);

        // Add Login Button
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 15, 0); // 15px gap between Login and Sign Up
        formPanel.add(btnLogin, gbc);

        // --- NEW: Add Sign Up Button ---
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0); // Bottom of the list
        formPanel.add(btnSignUp, gbc);

        // --- Title Styling ---
        JLabel lblTitle = new JLabel("Rajarata Digital Bank", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(new Color(44, 62, 80)); 
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel lblSubtitle = new JLabel("Sign in to your account", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSubtitle.setForeground(new Color(120, 120, 120));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.add(lblTitle);
        titlePanel.add(lblSubtitle);

        cardPanel.add(titlePanel, BorderLayout.NORTH);
        cardPanel.add(formPanel, BorderLayout.CENTER);
        
        add(cardPanel);

        // --- Action Listeners ---
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        // --- NEW: Sign Up Action Listener ---
        btnSignUp.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // Close login window
                new ui.SignUpWindow().setVisible(true); // Open sign-up window
            }
        });
    }

    private void handleLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        User loggedInUser = null;

        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                loggedInUser = user;
                break;
            }
        }

        if (loggedInUser != null) {
            JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + loggedInUser.getUsername());
            this.setVisible(false);

            if (loggedInUser instanceof model.user.Customer) {
                ui.CustomerDashboard dashboard = new ui.CustomerDashboard((model.user.Customer) loggedInUser);
                dashboard.setVisible(true);
            } else if (loggedInUser instanceof model.user.Admin) {
                ui.AdminDashboard dashboard = new ui.AdminDashboard((model.user.Admin) loggedInUser);
                dashboard.setVisible(true);
            } else if (loggedInUser instanceof model.user.Staff) {
                ui.StaffDashboard dashboard = new ui.StaffDashboard((model.user.Staff) loggedInUser);
                dashboard.setVisible(true);
            }
            
        } else {
            txtPassword.setText("");
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}