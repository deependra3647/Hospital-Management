import controller.AdminController;
import controller.DoctorController;
import controller.ReceptionistController;
import model.User;
import service.UserService;
import storage.FileManager;

import java.util.Scanner;

public class Main {
    private static UserService userService = new UserService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== HOSPITAL MANAGEMENT SYSTEM ===");
        System.out.println("Initializing system...");
        
        // Ensure data directory exists
        FileManager.ensureDataDirectory();
        
        // Initialize default users
        userService.initializeDefaultUsers();
        
        // Start login process
        showLoginMenu();
    }

    private static void showLoginMenu() {
        while (true) {
            System.out.println("\n=== LOGIN SYSTEM ===");
            System.out.print("Username: ");
            String username = scanner.nextLine();
            
            System.out.print("Password: ");
            String password = scanner.nextLine();
            
            User user = userService.authenticate(username, password);
            
            if (user != null) {
                System.out.println("Login successful! Welcome, " + user.getUsername());
                redirectToDashboard(user);
            } else {
                System.out.println("Invalid credentials! Please try again.");
                System.out.print("Do you want to try again? (y/n): ");
                String choice = scanner.nextLine();
                if (!choice.equalsIgnoreCase("y")) {
                    System.out.println("Goodbye!");
                    break;
                }
            }
        }
    }

    private static void redirectToDashboard(User user) {
        switch (user.getRole()) {
            case "ADMIN":
                AdminController adminController = new AdminController();
                adminController.showAdminMenu();
                break;
            case "DOCTOR":
                DoctorController doctorController = new DoctorController(user.getUsername());
                doctorController.showDoctorMenu();
                break;
            case "RECEPTIONIST":
                ReceptionistController receptionistController = new ReceptionistController();
                receptionistController.showReceptionistMenu();
                break;
            default:
                System.out.println("Unknown role: " + user.getRole());
        }
    }
}