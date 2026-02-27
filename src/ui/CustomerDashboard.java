package ui;

import javax.swing.*;

import model.account.Account;
import model.user.Customer;
import repository.AccountRepository;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List; // Added this import for the List!

public class CustomerDashboard extends JFrame {

    private Customer loggedInCustomer;

    public CustomerDashboard(Customer customer) {
        this.loggedInCustomer = customer;

        setTitle("Rajarata Digital Bank - Customer Dashboard");
        setSize(1200, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        setLocationRelativeTo(null); 
        
        // --- Main Window Background Color ---
        getContentPane().setBackground(new Color(240, 244, 248));
        setLayout(new BorderLayout());

        // Top Panel: Header
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(41, 128, 185)); // Bank Blue
        topPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20)); 
        JLabel lblWelcome = new JLabel("Welcome, " + loggedInCustomer.getUsername() + "!", SwingConstants.CENTER);
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 36)); 
        topPanel.add(lblWelcome);

        // --- FIXED: Increased to 5 rows to fit the new button! ---
        JPanel menuPanel = new JPanel(new GridLayout(5, 2, 25, 25)); 
        menuPanel.setBackground(new Color(240, 244, 248)); 
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80)); // Slightly reduced vertical padding to fit the extra row

        // --- Declared all buttons including the new one ---
        JButton btnViewAccounts = new JButton("View Accounts & Balances");
        JButton btnOpenAccount = new JButton("Open New Account"); // NEW BUTTON
        JButton btnDeposit = new JButton("Deposit Funds");
        JButton btnWithdraw = new JButton("Withdraw Funds");
        JButton btnTransfer = new JButton("Transfer Funds");
        JButton btnPayBills = new JButton("Pay Bills");
        JButton btnHistory = new JButton("Transaction History");
        JButton btnApplyLoan = new JButton("Apply for Loan");
        JButton btnSimulateInterest = new JButton("Simulate Interest");
        JButton btnLogout = new JButton("Logout");

        // Apply one consistent button theme across the dashboard
        Color primaryButtonColor = new Color(52, 152, 219);
        styleButton(btnViewAccounts, primaryButtonColor);
        styleButton(btnOpenAccount, primaryButtonColor);
        styleButton(btnDeposit, primaryButtonColor);
        styleButton(btnWithdraw, primaryButtonColor);
        styleButton(btnTransfer, primaryButtonColor);
        styleButton(btnPayBills, primaryButtonColor);
        styleButton(btnApplyLoan, primaryButtonColor);
        styleButton(btnSimulateInterest, primaryButtonColor);
        styleButton(btnHistory, primaryButtonColor);
        styleButton(btnLogout, primaryButtonColor);

        // Add to panel (Order matters here for the grid layout!)
        menuPanel.add(btnViewAccounts);
        menuPanel.add(btnOpenAccount);
        menuPanel.add(btnDeposit);
        menuPanel.add(btnWithdraw);
        menuPanel.add(btnTransfer);
        menuPanel.add(btnPayBills);
        menuPanel.add(btnApplyLoan);
        menuPanel.add(btnSimulateInterest);
        menuPanel.add(btnHistory);
        menuPanel.add(btnLogout);

        add(topPanel, BorderLayout.NORTH);
        add(menuPanel, BorderLayout.CENTER);

        // --- ACTION LISTENERS ---

        btnViewAccounts.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] currencies = {"LKR", "USD", "EUR", "GBP"};
                String selectedCurrency = (String) JOptionPane.showInputDialog(
                        CustomerDashboard.this, 
                        "Select currency to view your balances in:", 
                        "Currency Selection", 
                        JOptionPane.QUESTION_MESSAGE, null, currencies, currencies[0]);
                
                    if (selectedCurrency == null) return;

                repository.AccountRepository repo = new repository.AccountRepository();
                java.util.List<model.account.Account> allAccounts = repo.loadAccounts();
                
                StringBuilder sb = new StringBuilder("=== Your Accounts ===\n");
                sb.append("Displaying all balances in: ").append(selectedCurrency).append("\n\n");
                boolean hasAccounts = false;

                for (model.account.Account acc : allAccounts) {
                    if (acc.getCustomerId().equals(loggedInCustomer.getUserId())) {
                        double convertedBalance = util.CurrencyConverter.convertFromLKR(acc.getBalance(), selectedCurrency);
                        
                        sb.append("Account ID: ").append(acc.getAccountId()).append("\n")
                          .append("Type: ").append(acc.getClass().getSimpleName()).append("\n")
                          .append("Balance: ").append(String.format("%.2f", convertedBalance)).append(" ").append(selectedCurrency).append("\n")
                          .append("---------------------------\n");
                        hasAccounts = true;
                    }
                }

                if (!hasAccounts) {
                    sb.append("You do not have any active accounts.\nClick 'Open New Account' to get started!");
                }

                JOptionPane.showMessageDialog(CustomerDashboard.this, sb.toString(), "Account Balances", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnDeposit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                repository.AccountRepository repo = new repository.AccountRepository();
                java.util.List<model.account.Account> allAccounts = repo.loadAccounts();
                
                String accountId = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter Account ID to deposit into (e.g., ACC-001):");
                
                if (accountId == null || accountId.trim().isEmpty()) return;
                
                accountId = accountId.trim(); 

                model.account.Account targetAccount = null;
                for (model.account.Account acc : allAccounts) {
                    if (acc.getAccountId().equalsIgnoreCase(accountId) && acc.getCustomerId().equals(loggedInCustomer.getUserId())) {
                        targetAccount = acc;
                        break;
                    }
                }

                if (targetAccount == null) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Account not found or does not belong to you.\nMake sure you type the exact ID (e.g., ACC-001).", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String amountStr = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter deposit amount:");
                if (amountStr == null || amountStr.trim().isEmpty()) return;
                
                try {
                    double amount = Double.parseDouble(amountStr);
                    targetAccount.deposit(amount);
                    repo.saveAccounts(allAccounts);
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Successfully deposited " + amount + "\nNew Balance: " + targetAccount.getBalance(), "Success", JOptionPane.INFORMATION_MESSAGE);
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Please enter a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (exception.InvalidAmountException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, ex.getMessage(), "Deposit Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnWithdraw.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                repository.AccountRepository repo = new repository.AccountRepository();
                java.util.List<model.account.Account> allAccounts = repo.loadAccounts();
                
                String accountId = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter Account ID to withdraw from (e.g., ACC-001):");
                if (accountId == null || accountId.trim().isEmpty()) return;
                accountId = accountId.trim();

                model.account.Account targetAccount = null;
                for (model.account.Account acc : allAccounts) {
                    if (acc.getAccountId().equalsIgnoreCase(accountId) && acc.getCustomerId().equals(loggedInCustomer.getUserId())) {
                        targetAccount = acc;
                        break;
                    }
                }

                if (targetAccount == null) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Account not found or does not belong to you.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String amountStr = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter withdrawal amount:");
                if (amountStr == null || amountStr.trim().isEmpty()) return;
                
                try {
                    double amount = Double.parseDouble(amountStr);

                    service.FraudDetectionService fraudService = new service.FraudDetectionService();
                    fraudService.checkForFraud(amount);

                    boolean success = targetAccount.withdraw(amount);
                    
                    if (success) {
                        repo.saveAccounts(allAccounts);
                        JOptionPane.showMessageDialog(CustomerDashboard.this, "Successfully withdrew " + amount + "\nNew Balance: " + targetAccount.getBalance(), "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Please enter a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (exception.SuspiciousTransactionException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, ex.getMessage(), "SECURITY ALERT", JOptionPane.WARNING_MESSAGE);
                } catch (exception.InvalidAmountException | exception.InsufficientFundsException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, ex.getMessage(), "Withdrawal Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnTransfer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                repository.AccountRepository repo = new repository.AccountRepository();
                java.util.List<model.account.Account> allAccounts = repo.loadAccounts();
                
                String fromAccountId = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter YOUR Account ID to transfer FROM:");
                if (fromAccountId == null || fromAccountId.trim().isEmpty()) return;
                
                model.account.Account fromAccount = null;
                for (model.account.Account acc : allAccounts) {
                    if (acc.getAccountId().equalsIgnoreCase(fromAccountId.trim()) && acc.getCustomerId().equals(loggedInCustomer.getUserId())) {
                        fromAccount = acc;
                        break;
                    }
                }

                if (fromAccount == null) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Your account not found.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String toAccountId = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter DESTINATION Account ID to transfer TO:");
                if (toAccountId == null || toAccountId.trim().isEmpty()) return;
                
                model.account.Account toAccount = null;
                for (model.account.Account acc : allAccounts) {
                    if (acc.getAccountId().equalsIgnoreCase(toAccountId.trim())) {
                        toAccount = acc;
                        break;
                    }
                }

                if (toAccount == null) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Destination account not found in the bank system.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String amountStr = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter transfer amount:");
                if (amountStr == null || amountStr.trim().isEmpty()) return;
                
                try {
                    double amount = Double.parseDouble(amountStr);

                    service.FraudDetectionService fraudService = new service.FraudDetectionService();
                    fraudService.checkForFraud(amount);

                    boolean success = fromAccount.withdraw(amount);
                    
                    if (success) {
                        toAccount.deposit(amount);
                        repo.saveAccounts(allAccounts);
                        JOptionPane.showMessageDialog(CustomerDashboard.this, "Successfully transferred " + amount + "\nNew Balance: " + fromAccount.getBalance(), "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Please enter a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (exception.SuspiciousTransactionException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, ex.getMessage(), "SECURITY ALERT", JOptionPane.WARNING_MESSAGE);
                } catch (exception.InvalidAmountException | exception.InsufficientFundsException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, ex.getMessage(), "Transfer Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnPayBills.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                repository.AccountRepository repo = new repository.AccountRepository();
                java.util.List<model.account.Account> allAccounts = repo.loadAccounts();
                
                String accountId = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter Account ID to pay from (e.g., ACC-001):");
                if (accountId == null || accountId.trim().isEmpty()) return;
                
                model.account.Account fromAccount = null;
                for (model.account.Account acc : allAccounts) {
                    if (acc.getAccountId().equalsIgnoreCase(accountId.trim()) && acc.getCustomerId().equals(loggedInCustomer.getUserId())) {
                        fromAccount = acc;
                        break;
                    }
                }

                if (fromAccount == null) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Account not found or does not belong to you.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String[] billTypes = {"Electricity", "Water", "Internet", "Telephone"};
                String selectedBill = (String) JOptionPane.showInputDialog(CustomerDashboard.this, 
                        "Select Utility to Pay:", "Bill Payment", 
                        JOptionPane.QUESTION_MESSAGE, null, billTypes, billTypes[0]);
                
                if (selectedBill == null) return;

                String refNumber = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter your " + selectedBill + " Account/Reference Number:");
                if (refNumber == null || refNumber.trim().isEmpty()) return;

                String amountStr = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter bill amount to pay:");
                if (amountStr == null || amountStr.trim().isEmpty()) return;
                
                try {
                    double amount = Double.parseDouble(amountStr);

                    boolean success = fromAccount.withdraw(amount);
                    
                    if (success) {
                        repo.saveAccounts(allAccounts);
                        
                        String successMessage = "Bill Payment Successful!\n"
                                + "Paid: " + amount + " to " + selectedBill + "\n"
                                + "Ref Number: " + refNumber + "\n"
                                + "Your New Balance: " + fromAccount.getBalance();
                                
                        JOptionPane.showMessageDialog(CustomerDashboard.this, successMessage, "Payment Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                    
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Please enter a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (exception.InvalidAmountException | exception.InsufficientFundsException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Payment Failed: " + ex.getMessage(), "Payment Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnApplyLoan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String amountStr = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter desired loan amount (LKR):");
                if (amountStr == null || amountStr.trim().isEmpty()) return;

                String monthsStr = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter loan duration (in months):");
                if (monthsStr == null || monthsStr.trim().isEmpty()) return;

                try {
                    double principal = Double.parseDouble(amountStr);
                    int months = Integer.parseInt(monthsStr);

                    if (principal <= 0 || months <= 0) {
                        JOptionPane.showMessageDialog(CustomerDashboard.this, "Amount and duration must be greater than zero.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    double annualRate = 0.12;
                    double monthlyRate = annualRate / 12.0;

                    double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, months)) / (Math.pow(1 + monthlyRate, months) - 1);
                    double totalPayment = emi * months;

                    String schedule = String.format(
                        "=== Loan Application Summary ===\n" +
                        "Principal Amount: %.2f LKR\n" +
                        "Interest Rate: 12%% Annual\n" +
                        "Duration: %d Months\n\n" +
                        "Monthly Installment (EMI): %.2f LKR\n" +
                        "Total Amount to Repay: %.2f LKR\n\n" +
                        "Do you want to accept these terms and submit?",
                        principal, months, emi, totalPayment
                    );

                    int confirm = JOptionPane.showConfirmDialog(CustomerDashboard.this, schedule, "Confirm Loan", JOptionPane.YES_NO_OPTION);

                    if (confirm == JOptionPane.YES_OPTION) {
                        repository.AccountRepository repo = new repository.AccountRepository();
                        java.util.List<model.account.Account> allAccounts = repo.loadAccounts();
                        
                        String accountId = JOptionPane.showInputDialog(CustomerDashboard.this, "Application Approved!\nEnter your Account ID to deposit funds (e.g., ACC-001):");
                        if (accountId == null || accountId.trim().isEmpty()) return;

                        model.account.Account targetAccount = null;
                        for (model.account.Account acc : allAccounts) {
                            if (acc.getAccountId().equalsIgnoreCase(accountId.trim()) && acc.getCustomerId().equals(loggedInCustomer.getUserId())) {
                                targetAccount = acc;
                                break;
                            }
                        }

                        if (targetAccount != null) {
                            targetAccount.deposit(principal);
                            repo.saveAccounts(allAccounts);
                            
                            JOptionPane.showMessageDialog(CustomerDashboard.this, 
                                "Success! Loan of " + principal + " LKR has been deposited into " + targetAccount.getAccountId() + ".\n" +
                                "New Balance: " + targetAccount.getBalance(), 
                                "Loan Disbursed", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(CustomerDashboard.this, "Account not found. Loan cancelled.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Please enter valid numbers only.", "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (exception.InvalidAmountException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Deposit error: " + ex.getMessage(), "System Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnSimulateInterest.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                repository.AccountRepository repo = new repository.AccountRepository();
                java.util.List<model.account.Account> allAccounts = repo.loadAccounts();
                
                String accountId = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter your Savings Account ID to simulate (e.g., ACC-001):");
                if (accountId == null || accountId.trim().isEmpty()) return;
                
                model.account.Account targetAccount = null;
                for (model.account.Account acc : allAccounts) {
                    if (acc.getAccountId().equalsIgnoreCase(accountId.trim()) && acc.getCustomerId().equals(loggedInCustomer.getUserId())) {
                        targetAccount = acc;
                        break;
                    }
                }

                if (targetAccount == null) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Account not found or does not belong to you.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (!(targetAccount instanceof model.account.SavingsAccount)) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Interest simulation is only available for Savings Accounts.", "Notice", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String yearsStr = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter the number of years to simulate:");
                if (yearsStr == null || yearsStr.trim().isEmpty()) return;

                try {
                    int years = Integer.parseInt(yearsStr);
                    if (years <= 0 || years > 50) {
                        JOptionPane.showMessageDialog(CustomerDashboard.this, "Please enter a valid timeframe (1-50 years).", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    double principal = targetAccount.getBalance();
                    double annualRate = 0.05;
                    
                    double futureBalance = principal * Math.pow(1 + annualRate, years);
                    double interestEarned = futureBalance - principal;

                    String projection = String.format(
                        "=== Financial Projection ===\n\n" +
                        "Current Balance: %.2f LKR\n" +
                        "Annual Interest Rate: 5%%\n" +
                        "Time Period: %d Years\n\n" +
                        "Projected Interest Earned: %.2f LKR\n" +
                        "Future Account Balance: %.2f LKR\n\n" +
                        "Note: This is an estimate based on annual compounding.",
                        principal, years, interestEarned, futureBalance
                    );

                    JOptionPane.showMessageDialog(CustomerDashboard.this, projection, "Interest Simulator", JOptionPane.INFORMATION_MESSAGE);

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Please enter a valid whole number for years.", "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // --- THE FIXED OPEN ACCOUNT LISTENER ---
        btnOpenAccount.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] accountTypes = {"Savings Account", "Current Account"};
                JComboBox<String> typeDropdown = new JComboBox<>(accountTypes);
                
                String[] currencies = {"LKR", "USD", "EUR"};
                JComboBox<String> currencyDropdown = new JComboBox<>(currencies);
                
                JTextField txtInitialDeposit = new JTextField("0.00");

                JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
                formPanel.add(new JLabel("Select Account Type:"));
                formPanel.add(typeDropdown);
                formPanel.add(new JLabel("Select Currency:"));
                formPanel.add(currencyDropdown);
                formPanel.add(new JLabel("Initial Deposit Amount:"));
                formPanel.add(txtInitialDeposit);

                int result = JOptionPane.showConfirmDialog(CustomerDashboard.this, formPanel, 
                        "Open New Bank Account", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION) {
                    try {
                        String selectedType = (String) typeDropdown.getSelectedItem();
                        String selectedCurrency = (String) currencyDropdown.getSelectedItem();
                        double initialDeposit = Double.parseDouble(txtInitialDeposit.getText().trim());

                        if (initialDeposit < 0) {
                            JOptionPane.showMessageDialog(CustomerDashboard.this, "Deposit cannot be negative!", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        AccountRepository repo = new AccountRepository();
                        List<Account> allAccounts = repo.loadAccounts();
                        
                        String newAccountId = "ACC-" + String.format("%04d", allAccounts.size() + 1);
                        Account newAccount = null;
                        String myCustomerId = loggedInCustomer.getUserId();

                        if (selectedType.equals("Savings Account")) {
                            newAccount = new model.account.SavingsAccount(newAccountId, myCustomerId, initialDeposit, selectedCurrency);
                        } else if (selectedType.equals("Current Account")) {
                            newAccount = new model.account.CheckingAccount(newAccountId, myCustomerId, initialDeposit, selectedCurrency, 50000.00); // Added a default overdraft limit for checking accounts
                        }

                        if (newAccount != null) {
                            allAccounts.add(newAccount);
                            repo.saveAccounts(allAccounts); 
                            
                            JOptionPane.showMessageDialog(CustomerDashboard.this, 
                                "Success! Your new " + selectedType + " is open.\nAccount Number: " + newAccountId + "\nBalance: " + initialDeposit + " " + selectedCurrency, 
                                "Account Opened", JOptionPane.INFORMATION_MESSAGE);
                        }

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(CustomerDashboard.this, "Please enter a valid number for the deposit.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnHistory.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 1. Ask for the Account ID
                String accountId = JOptionPane.showInputDialog(CustomerDashboard.this, "Enter Account ID to view history (e.g., ACC-0001):");
                if (accountId == null || accountId.trim().isEmpty()) return;

                // 2. Find the Account
                repository.AccountRepository repo = new repository.AccountRepository();
                java.util.List<model.account.Account> allAccounts = repo.loadAccounts();
                
                model.account.Account targetAccount = null;
                for (model.account.Account acc : allAccounts) {
                    if (acc.getAccountId().equalsIgnoreCase(accountId.trim()) && acc.getCustomerId().equals(loggedInCustomer.getUserId())) {
                        targetAccount = acc;
                        break;
                    }
                }

                if (targetAccount == null) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "Account not found or does not belong to you.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 3. Get the history list
                java.util.List<model.transaction.Transaction> history = targetAccount.getTransactionHistory();
                
                if (history.isEmpty()) {
                    JOptionPane.showMessageDialog(CustomerDashboard.this, "No transactions found for this account.", "Transaction History", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // 4. Build the JTable
                String[] columnNames = {"Date", "TXN ID", "Type", "Description", "Amount"};
                Object[][] data = new Object[history.size()][5];

                // Formatter for your LocalDateTime
                java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

                // Loop backwards so newest transactions show up at the top
                int rowIndex = 0;
                for (int i = history.size() - 1; i >= 0; i--) {
                    model.transaction.Transaction tx = history.get(i);
                    
                    data[rowIndex][0] = tx.getTimestamp().format(formatter);
                    data[rowIndex][1] = tx.getTransactionId();
                    data[rowIndex][2] = tx.getType().toString(); // Converts Enum to String
                    data[rowIndex][3] = tx.getDescription();
                    data[rowIndex][4] = String.format("%.2f", tx.getAmount());
                    
                    rowIndex++;
                }

                JTable table = new JTable(data, columnNames);
                table.setEnabled(false); // Make it read-only
                table.setRowHeight(30);
                
                JScrollPane scrollPane = new JScrollPane(table);
                scrollPane.setPreferredSize(new java.awt.Dimension(700, 350));

                JOptionPane.showMessageDialog(CustomerDashboard.this, scrollPane, "Transaction History: " + targetAccount.getAccountId(), JOptionPane.PLAIN_MESSAGE);
            }
        });

        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(CustomerDashboard.this, "Successfully logged out. Goodbye, " + loggedInCustomer.getUsername() + "!");
                dispose(); 
                new ui.LoginWindow().setVisible(true); 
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