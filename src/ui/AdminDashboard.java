package ui;

import model.user.Admin;
import model.user.Customer;
import model.user.Staff;
import model.user.User;
import repository.UserRepository;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AdminDashboard extends JFrame {

    private Admin loggedInAdmin;

    public AdminDashboard(Admin admin) {
        this.loggedInAdmin = admin;

        setTitle("Rajarata Bank - Admin Portal");
        setSize(1000, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        getContentPane().setBackground(new Color(240, 244, 248));
        setLayout(new BorderLayout());

        // Top Panel: Header
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(46, 204, 113)); 
        topPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20)); 
        JLabel lblWelcome = new JLabel("Admin Portal: " + loggedInAdmin.getUsername(), SwingConstants.CENTER);
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 36)); 
        topPanel.add(lblWelcome);

        // Center Panel: Button Grid
        JPanel menuPanel = new JPanel(new GridLayout(2, 2, 25, 25)); 
        menuPanel.setBackground(new Color(240, 244, 248)); 
        menuPanel.setBorder(BorderFactory.createEmptyBorder(60, 80, 60, 80));

        JButton btnViewUsers = new JButton("View All System Users");
        JButton btnSystemLogs = new JButton("View System Logs");
        JButton btnAddUser = new JButton("Add New User"); // --- NEW BUTTON ---
        JButton btnLogout = new JButton("Logout");

        // Apply one consistent button theme for this page
        Color primaryButtonColor = new Color(46, 204, 113);
        styleButton(btnViewUsers, primaryButtonColor);
        styleButton(btnSystemLogs, primaryButtonColor);
        styleButton(btnAddUser, primaryButtonColor);
        styleButton(btnLogout, primaryButtonColor);

        menuPanel.add(btnViewUsers);
        menuPanel.add(btnSystemLogs);
        menuPanel.add(btnAddUser); // --- REPLACED EMPTY SPACE WITH NEW BUTTON ---
        menuPanel.add(btnLogout);

        add(topPanel, BorderLayout.NORTH);
        add(menuPanel, BorderLayout.CENTER);


        // --- ACTION LISTENERS ---

        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(AdminDashboard.this, "Admin session terminated.");
                dispose();
                new ui.LoginWindow().setVisible(true);
            }
        });

        btnSystemLogs.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(AdminDashboard.this, "System Logs module coming soon!");
            }
        });

        btnViewUsers.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                UserRepository repo = new UserRepository();
                List<User> allUsers = repo.loadUsers();
                
                StringBuilder sb = new StringBuilder("=== Registered System Users ===\n\n");
                
                for (User u : allUsers) {
                    sb.append("ID: ").append(u.getUserId()).append("\n")
                      .append("Username: ").append(u.getUsername()).append("\n")
                      .append("Role: ").append(u.getClass().getSimpleName()).append("\n")
                      .append("-------------------------------\n");
                }
                
                JTextArea textArea = new JTextArea(sb.toString());
                textArea.setEditable(false);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(700, 420));
                
                JOptionPane.showMessageDialog(AdminDashboard.this, scrollPane, "System Directory", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        // --- NEW ACTION LISTENER FOR ADDING USERS ---
        btnAddUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = JOptionPane.showInputDialog(AdminDashboard.this, "Enter new username:");
                if (username == null || username.trim().isEmpty()) return;

                String password = JOptionPane.showInputDialog(AdminDashboard.this, "Enter temporary password:");
                if (password == null || password.trim().isEmpty()) return;

                String[] roles = {"Customer", "Staff", "Admin"};
                String selectedRole = (String) JOptionPane.showInputDialog(
                        AdminDashboard.this, 
                        "Select User Role:", 
                        "Role Selection", 
                        JOptionPane.QUESTION_MESSAGE, null, roles, roles[0]);
                
                if (selectedRole == null) return;

                UserRepository repo = new UserRepository();
                List<User> allUsers = repo.loadUsers();
                
                // Generate a simple ID (e.g., USR-004) based on list size
                String newId = "USR-" + String.format("%03d", allUsers.size() + 1);

                User newUser = null;
                
                // Create the object based on role. Notice Admin has the 4th parameter!
               // Create the object based on role. Notice we are adding default placeholder values!
                if (selectedRole.equals("Customer")) {
                    // Added default email and phone number
                    newUser = new Customer(newId, username, password, "no-email@bank.com", "0000000000");
                } else if (selectedRole.equals("Staff")) {
                    // Added default branch code
                    newUser = new Staff(newId, username, password, "MAIN-BRANCH");
                } else if (selectedRole.equals("Admin")) {
                    // Added default admin level
                    newUser = new Admin(newId, username, password, "Standard"); 
                }

                if (newUser != null) {
                    allUsers.add(newUser);
                    
                    try {
                        repo.saveUsers(allUsers); 
                        JOptionPane.showMessageDialog(AdminDashboard.this, 
                            "User created successfully!\nID: " + newId + "\nRole: " + selectedRole + "\nUsername: " + username, 
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Error saving user to file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 22));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE); 
        button.setFocusPainted(false); 
        button.setBorderPainted(false); 
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
        button.setPreferredSize(new Dimension(280, 70)); 
    }
}