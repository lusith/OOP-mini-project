package model.user;

public class Customer extends User {
    private String email;
    private String phoneNumber;

    public Customer(String userId, String username, String password, String email, String phoneNumber) {
        super(userId, username, password);
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    @Override
    public void showDashboard() {
        System.out.println("Welcome to the Customer Dashboard, " + getUsername() + "!");
    }

    public String getEmail() {return email;}
    public String getPhoneNumber() {return phoneNumber;}
} 
    

