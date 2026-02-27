package model.user;

public class Staff extends User {
private String branchCode;

public Staff(String userId, String username, String password, String branchCode) {
    super(userId, username, password);
    this.branchCode = branchCode;
}

@Override
public void showDashboard() {
    System.out.println(" ===STAFF DASHBOARD ===");
    System.out.println("Welcome, " + getUsername() + " (Branch: " + branchCode + ")");
    System.out.println("1. Review loan Applications");
    System.out.println("2. Monitor Transactions");
    System.out.println("3. View Customer Accounts");
    System.out.println("4. logout");
    System.out.println("=======================");
}

public String getBranchCode() { return branchCode; }
    
}
