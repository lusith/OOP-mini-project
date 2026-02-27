package ui;

import model.user.Staff;
import model.account.Account;
import repository.AccountRepository;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class StaffDashboard extends JFrame {

    private Staff loggedInStaff;

    public StaffDashboard(Staff staff) {
        this.loggedInStaff = staff;

        setTitle("Rajarata Bank - Staff Terminal");
        setSize(1000, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // --- UPGRADE: Main Window Background Color ---
        getContentPane().setBackground(new Color(240, 244, 248));
        setLayout(new BorderLayout());

        // Top Panel: Header
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(230, 126, 34)); // Professional Amber
        topPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20)); // Thicker padding
        JLabel lblWelcome = new JLabel("Staff Terminal: " + loggedInStaff.getUsername(), SwingConstants.CENTER);
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 36)); // Slightly larger font
        topPanel.add(lblWelcome);

        // Center Panel: Button Grid
        JPanel menuPanel = new JPanel(new GridLayout(2, 2, 25, 25)); // Slightly wider gaps
        menuPanel.setBackground(new Color(240, 244, 248)); // Match the frame background
        
        // Add padding around the entire grid so buttons don't touch the edges
        menuPanel.setBorder(BorderFactory.createEmptyBorder(60, 80, 60, 80));

        JButton btnViewAllAccounts = new JButton("View All Accounts");
        JButton btnSearchAccount = new JButton("Search Account");
        JButton btnLogout = new JButton("Logout");

        // Apply one consistent button theme for this page
        Color primaryButtonColor = new Color(230, 126, 34);
        styleButton(btnViewAllAccounts, primaryButtonColor);
        styleButton(btnSearchAccount, primaryButtonColor);
        styleButton(btnLogout, primaryButtonColor);

        menuPanel.add(btnViewAllAccounts);
        menuPanel.add(btnSearchAccount);
        menuPanel.add(new JLabel("")); // Empty space placeholder
        menuPanel.add(btnLogout);

        add(topPanel, BorderLayout.NORTH);
        add(menuPanel, BorderLayout.CENTER);

        // --- ALL ACTION LISTENERS REMAIN EXACTLY THE SAME ---

        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(StaffDashboard.this, "Staff session terminated.");
                dispose();
                new ui.LoginWindow().setVisible(true);
            }
        });

        btnViewAllAccounts.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                AccountRepository repo = new AccountRepository();
                List<Account> allAccounts = repo.loadAccounts();
                
                StringBuilder sb = new StringBuilder("=== All Bank Accounts ===\n\n");
                
                for (Account acc : allAccounts) {
                    sb.append("Account ID: ").append(acc.getAccountId()).append("\n")
                      .append("Customer ID: ").append(acc.getCustomerId()).append("\n")
                      .append("Type: ").append(acc.getClass().getSimpleName()).append("\n")
                      .append("Balance: ").append(acc.getBalance()).append(" ").append(acc.getCurrency()).append("\n")
                      .append("-------------------------------\n");
                }
                
                JTextArea textArea = new JTextArea(sb.toString());
                textArea.setEditable(false);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(700, 430));
                
                JOptionPane.showMessageDialog(StaffDashboard.this, scrollPane, "Bank Account Directory", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnSearchAccount.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String searchId = JOptionPane.showInputDialog(StaffDashboard.this, "Enter Account ID to search (e.g., ACC-001):");
                if (searchId == null || searchId.trim().isEmpty()) return;

                AccountRepository repo = new AccountRepository();
                List<Account> allAccounts = repo.loadAccounts();
                
                Account foundAccount = null;
                for (Account acc : allAccounts) {
                    if (acc.getAccountId().equalsIgnoreCase(searchId.trim())) {
                        foundAccount = acc;
                        break;
                    }
                }

                if (foundAccount != null) {
                    String details = "=== Account Found ===\n\n" +
                                     "Account ID: " + foundAccount.getAccountId() + "\n" +
                                     "Customer ID: " + foundAccount.getCustomerId() + "\n" +
                                     "Account Type: " + foundAccount.getClass().getSimpleName() + "\n" +
                                     "Current Balance: " + foundAccount.getBalance() + " " + foundAccount.getCurrency();
                    JOptionPane.showMessageDialog(StaffDashboard.this, details, "Search Result", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(StaffDashboard.this, "No account found with ID: " + searchId, "Not Found", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
    }

    // --- UPGRADE: Upgraded styleButton method to apply colors and flat design ---
    private void styleButton(JButton button, Color bgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 22));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE); // White text
        button.setFocusPainted(false); // Remove dotted focus ring
        button.setBorderPainted(false); // Remove default 3D border
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Hand cursor on hover
        button.setPreferredSize(new Dimension(280, 70)); // Slightly taller
    }
}