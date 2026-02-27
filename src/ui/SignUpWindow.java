package ui;

import model.user.Customer;
import model.user.User;
import repository.UserRepository;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class SignUpWindow extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtEmail;
    private JTextField txtPhone;

    public SignUpWindow() {
        setTitle("Rajarata Bank - Customer Registration");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        getContentPane().setBackground(new Color(240, 244, 248));
        setLayout(new BorderLayout());

        // --- Header Panel ---
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(41, 128, 185)); // Bank Blue
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        JLabel lblTitle = new JLabel("Create Your Account", SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        headerPanel.add(lblTitle);

        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridLayout(8, 1, 10, 5));
        formPanel.setBackground(new Color(240, 244, 248));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        formPanel.add(createLabel("Username:"));
        txtUsername = createTextField();
        formPanel.add(txtUsername);

        formPanel.add(createLabel("Password:"));
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        formPanel.add(txtPassword);

        formPanel.add(createLabel("Email Address:"));
        txtEmail = createTextField();
        formPanel.add(txtEmail);

        formPanel.add(createLabel("Phone Number:"));
        txtPhone = createTextField();
        formPanel.add(txtPhone);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        buttonPanel.setBackground(new Color(240, 244, 248));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 50, 40, 50));

        JButton btnBack = new JButton("Back to Login");
        JButton btnRegister = new JButton("Register");

        styleButton(btnBack, new Color(149, 165, 166)); // Gray back button
        styleButton(btnRegister, new Color(41, 128, 185)); // Blue register button

        buttonPanel.add(btnBack);
        buttonPanel.add(btnRegister);

        // --- Add to Frame ---
        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---
        btnBack.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new ui.LoginWindow().setVisible(true); // Go back to login
            }
        });

        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        // Basic validation
        if (username.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        UserRepository repo = new UserRepository();
        List<User> allUsers = repo.loadUsers();

        // Check if username already exists
        for (User u : allUsers) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                JOptionPane.showMessageDialog(this, "Username already taken. Please choose another.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        // Generate a new ID based on the current list size
        String newId = "USR-" + String.format("%03d", allUsers.size() + 1);

        // Create the new Customer
        Customer newCustomer = new Customer(newId, username, password, email, phone);
        allUsers.add(newCustomer);

        // Save to file
        repo.saveUsers(allUsers);

        JOptionPane.showMessageDialog(this, "Registration Successful!\nYou can now log in.", "Welcome", JOptionPane.INFORMATION_MESSAGE);
        
        // Go to login screen
        dispose();
        new ui.LoginWindow().setVisible(true);
    }

    // Helper methods for clean UI code
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return label;
    }

    private JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        return textField;
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 45));
    }
}