package main;

import model.user.User;
import repository.UserRepository;
import ui.LoginWindow;

import javax.swing.SwingUtilities;
import java.util.List;

public class Main {
    private static UserRepository userRepository = new UserRepository();
    
    public static void main(String[] args) {
        System.out.println("Starting Rajarata Digital Banking Application...");

        List<User> users = userRepository.loadUsers();

        repository.AccountRepository accountRepo = new repository.AccountRepository();
        java.util.List<model.account.Account> accounts = accountRepo.loadAccounts();
        if (accounts.isEmpty()) {
            accounts.add(new model.account.SavingsAccount("ACC-001", "U003", 5000.0, "LKR"));
            accounts.add(new model.account.CheckingAccount("ACC-002", "U003", 2000.0, "LKR", 10000.0));
            accountRepo.saveAccounts(accounts);
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginWindow loginWindow = new LoginWindow(users);
                loginWindow.setVisible(true);
            }
        });
    }
}