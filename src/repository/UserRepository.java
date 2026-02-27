package repository;

import model.user.User;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    
    // The file where users saved
    private final String FILE_NAME = "users.dat";

    // Saves the entire list of users to the file
    public void saveUsers(List<User> users) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(users);
            System.out.println("Users saved successfully to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    // Loads the list of users from the file
    @SuppressWarnings("unchecked")
    public List<User> loadUsers() {
        File file = new File(FILE_NAME);
        
        
        if (!file.exists()) {
            return new ArrayList<>();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (List<User>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading users: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}