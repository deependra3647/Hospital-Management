package service;

import model.User;
import storage.FileManager;

import java.util.List;

public class UserService {
    private static final String USERS_FILE = "users.txt";

    public User authenticate(String username, String password) {
        List<String> lines = FileManager.readFile(USERS_FILE);
        
        for (String line : lines) {
            User user = User.fromString(line);
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        
        return null;
    }

    public void initializeDefaultUsers() {
        List<String> lines = FileManager.readFile(USERS_FILE);
        
        if (lines.isEmpty()) {
            FileManager.appendToFile(USERS_FILE, "admin,admin123,ADMIN");
            FileManager.appendToFile(USERS_FILE, "doctor1,doc123,DOCTOR");
            FileManager.appendToFile(USERS_FILE, "receptionist1,rec123,RECEPTIONIST");
            System.out.println("Default users created:");
            System.out.println("Admin: admin/admin123");
            System.out.println("Doctor: doctor1/doc123");
            System.out.println("Receptionist: receptionist1/rec123");
        }
    }

    public boolean createDoctorAccount(String doctorName, String password) {
        // Check if username already exists
        if (userExists(doctorName)) {
            return false;
        }
        
        User newDoctor = new User(doctorName, password, "DOCTOR");
        FileManager.appendToFile(USERS_FILE, newDoctor.toString());
        return true;
    }

    public boolean deleteDoctorAccount(String doctorName) {
        List<String> lines = FileManager.readFile(USERS_FILE);
        List<String> updatedLines = new java.util.ArrayList<>();
        boolean doctorFound = false;
        
        for (String line : lines) {
            User user = User.fromString(line);
            if (user.getUsername().equals(doctorName) && user.getRole().equals("DOCTOR")) {
                doctorFound = true;
                // Skip this line (delete the doctor)
            } else {
                updatedLines.add(line);
            }
        }
        
        if (doctorFound) {
            FileManager.writeFile(USERS_FILE, updatedLines);
        }
        
        return doctorFound;
    }

    public boolean userExists(String username) {
        List<String> lines = FileManager.readFile(USERS_FILE);
        
        for (String line : lines) {
            User user = User.fromString(line);
            if (user.getUsername().equals(username)) {
                return true;
            }
        }
        
        return false;
    }

    public boolean isDoctorAccount(String username) {
        List<String> lines = FileManager.readFile(USERS_FILE);
        
        for (String line : lines) {
            User user = User.fromString(line);
            if (user.getUsername().equals(username) && user.getRole().equals("DOCTOR")) {
                return true;
            }
        }
        
        return false;
    }
}