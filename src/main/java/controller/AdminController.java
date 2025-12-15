package controller;

import model.DoctorSchedule;
import model.User;
import service.AppointmentService;
import service.DoctorScheduleService;
import service.UserService;

import java.util.List;
import java.util.Scanner;

public class AdminController {
    private DoctorScheduleService scheduleService;
    private AppointmentService appointmentService;
    private UserService userService;
    private Scanner scanner;

    public AdminController() {
        this.scheduleService = new DoctorScheduleService();
        this.appointmentService = new AppointmentService();
        this.userService = new UserService();
        this.scanner = new Scanner(System.in);
    }

    public void showAdminMenu() {
        while (true) {
            System.out.println("\n=== ADMIN DASHBOARD ===");
            System.out.println("1. Add Doctor & Create Account");
            System.out.println("2. View All Doctor Schedules");
            System.out.println("3. Delete Doctor (When Doctor Leaves Hospital)");
            System.out.println("4. Logout");
            System.out.print("Choose option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    addDoctorSchedule();
                    break;
                case 2:
                    viewAllSchedules();
                    break;
                case 3:
                    deleteDoctor();
                    break;
                case 4:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private void addDoctorSchedule() {
        System.out.print("Enter doctor name: ");
        String doctorName = scanner.nextLine();

        // Check if this is a new doctor (doesn't have an account yet)
        boolean isNewDoctor = !userService.isDoctorAccount(doctorName);
        String password = null;

        if (isNewDoctor) {
            System.out.println("\n🆕 This is a new doctor. Creating login account...");
            System.out.print("Enter password for Dr. " + doctorName + ": ");
            password = scanner.nextLine();
            
            if (password.trim().isEmpty()) {
                System.out.println("❌ Password cannot be empty!");
                return;
            }
            
            if (userService.userExists(doctorName)) {
                System.out.println("❌ Username already exists! Please choose a different doctor name.");
                return;
            }
        }

        System.out.print("Enter available days (e.g., Mon, Wed, Fri): ");
        String availableDays = scanner.nextLine();

        System.out.print("Enter available time (e.g., 9AM-5PM): ");
        String availableTime = scanner.nextLine();

        // Create doctor account first if new doctor
        if (isNewDoctor) {
            if (!userService.createDoctorAccount(doctorName, password)) {
                System.out.println("❌ Failed to create doctor account!");
                return;
            }
            System.out.println("✅ Doctor account created successfully!");
            System.out.println("📋 Login credentials:");
            System.out.println("   Username: " + doctorName);
            System.out.println("   Password: " + password);
            System.out.println("   Role: DOCTOR");
        }

        // Add the schedule
        DoctorSchedule schedule = new DoctorSchedule(doctorName, availableDays, availableTime);
        
        if (!scheduleService.addDoctorSchedule(schedule)) {
            System.out.println("Please check existing schedules and try again.");
            System.out.println("Tip: Use different time slots or days to avoid conflicts.");
            
            // If schedule creation failed and this was a new doctor, remove the account
            if (isNewDoctor) {
                userService.deleteDoctorAccount(doctorName);
                System.out.println("⚠️  Doctor account removed due to schedule creation failure.");
            }
        } else if (isNewDoctor) {
            System.out.println("\n🎉 New doctor successfully added to the system!");
            System.out.println("Dr. " + doctorName + " can now login with the provided credentials.");
        }
    }

    private void viewAllSchedules() {
        List<String> doctorNames = scheduleService.getAllDoctorNames();

        if (doctorNames.isEmpty()) {
            System.out.println("No doctor schedules found.");
            return;
        }

        System.out.println("\n=== ALL DOCTOR SCHEDULES ===");
        System.out.printf("%-20s %-50s%n", "Doctor Name", "Complete Schedule");
        System.out.println("-----------------------------------------------------------------------");

        for (String doctorName : doctorNames) {
            String consolidatedSchedule = scheduleService.getConsolidatedScheduleForDoctor(doctorName);
            System.out.printf("%-20s %-50s%n", doctorName, consolidatedSchedule);
        }
        
        System.out.println("\n=== DETAILED VIEW ===");
        for (String doctorName : doctorNames) {
            List<DoctorSchedule> doctorSchedules = scheduleService.getSchedulesByDoctor(doctorName);
            
            System.out.println("\n" + doctorName + ":");
            for (int i = 0; i < doctorSchedules.size(); i++) {
                DoctorSchedule schedule = doctorSchedules.get(i);
                System.out.println("  Schedule " + (i + 1) + ": " + 
                                 schedule.getAvailableDays() + " (" + 
                                 schedule.getAvailableTime() + ")");
            }
        }
    }

    private void deleteDoctor() {
        List<String> doctorNames = scheduleService.getAllDoctorNames();
        
        if (doctorNames.isEmpty()) {
            System.out.println("No doctors found in the system.");
            return;
        }

        System.out.println("\n=== DELETE DOCTOR ===");
        System.out.println("Available doctors:");
        for (int i = 0; i < doctorNames.size(); i++) {
            System.out.println((i + 1) + ". " + doctorNames.get(i));
        }

        System.out.print("Select doctor to delete (number): ");
        int choice;
        try {
            choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
        } catch (Exception e) {
            scanner.nextLine(); // consume invalid input
            System.out.println("Invalid input! Please enter a number.");
            return;
        }

        if (choice < 1 || choice > doctorNames.size()) {
            System.out.println("Invalid selection!");
            return;
        }

        String doctorToDelete = doctorNames.get(choice - 1);
        
        // Show doctor's current schedule and appointments
        System.out.println("\nDoctor to delete: " + doctorToDelete);
        System.out.println("Current schedule: " + scheduleService.getConsolidatedScheduleForDoctor(doctorToDelete));
        
        int appointmentCount = appointmentService.getAppointmentsByDoctor(doctorToDelete).size();
        if (appointmentCount > 0) {
            System.out.println("⚠️  WARNING: This doctor has " + appointmentCount + " existing appointments!");
            System.out.println("Deleting this doctor will also cancel all their appointments.");
        }

        System.out.print("\nAre you sure you want to delete Dr. " + doctorToDelete + "? (yes/no): ");
        String confirmation = scanner.nextLine().trim().toLowerCase();

        if (!confirmation.equals("yes") && !confirmation.equals("y")) {
            System.out.println("Doctor deletion cancelled.");
            return;
        }

        // Perform the deletion
        boolean scheduleDeleted = scheduleService.deleteDoctor(doctorToDelete);
        int deletedAppointments = appointmentService.deleteAppointmentsByDoctor(doctorToDelete);
        boolean accountDeleted = userService.deleteDoctorAccount(doctorToDelete);

        if (scheduleDeleted) {
            System.out.println("✅ Doctor " + doctorToDelete + " has been successfully removed from the system.");
            if (deletedAppointments > 0) {
                System.out.println("✅ " + deletedAppointments + " appointments have been cancelled.");
            }
            if (accountDeleted) {
                System.out.println("✅ Doctor login account has been deleted.");
            }
            System.out.println("Note: Please inform patients about cancelled appointments if any.");
        } else {
            System.out.println("❌ Error: Doctor not found or could not be deleted.");
        }
    }
}