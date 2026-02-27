package model.user;

public class Admin extends User {
    private String adminLevel;

    public Admin(String userId, String username, String password, String adminLevel) {
        super(userId, username, password);
        this.adminLevel = adminLevel;
    }   
    
    @Override
    public void showDashboard() {
        System.out.println(" ===ADMINISTRATOR DASHBOARD ===");
        System.out.println("Welcome, " + getUsername() + " (Admin Level: " + adminLevel + ")");
        System.out.println("1. Generate System Reports");
        System.out.println("2. Manage User Accounts");
        System.out.println("3. View Audit Logs");
        System.out.println("4. logout");
        System.out.println("===============================");
    }
    public String getAdminLevel() { return adminLevel; }
}
