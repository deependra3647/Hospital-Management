package controller;

import model.Appointment;
import model.Bill;
import model.DoctorSchedule;
import model.Patient;
import service.*;

import java.util.List;
import java.util.Scanner;

public class ReceptionistController {
    private PatientService patientService;
    private DoctorScheduleService scheduleService;
    private AppointmentService appointmentService;
    private BillService billService;
    private Scanner scanner;

    public ReceptionistController() {
        this.patientService = new PatientService();
        this.scheduleService = new DoctorScheduleService();
        this.appointmentService = new AppointmentService();
        this.billService = new BillService();
        this.scanner = new Scanner(System.in);
    }

    public void showReceptionistMenu() {
        while (true) {
            System.out.println("\n=== RECEPTIONIST DASHBOARD ===");
            System.out.println("1. Add Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. View Doctor Schedules");
            System.out.println("4. Create Appointment");
            System.out.println("5. Generate Bill");
            System.out.println("6. View Bill Details");
            System.out.println("7. Logout");
            System.out.print("Choose option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    addPatient();
                    break;
                case 2:
                    viewAllPatients();
                    break;
                case 3:
                    viewDoctorSchedules();
                    break;
                case 4:
                    createAppointment();
                    break;
                case 5:
                    generateBill();
                    break;
                case 6:
                    viewBillDetails();
                    break;
                case 7:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private void addPatient() {
        String patientId = patientService.generatePatientId();

        System.out.print("Enter patient name: ");
        String name = scanner.nextLine();

        System.out.print("Enter patient age: ");
        int age = scanner.nextInt();
        scanner.nextLine(); // consume newline

        System.out.print("Enter patient gender: ");
        String gender = scanner.nextLine();

        System.out.print("Enter patient phone: ");
        String phone = scanner.nextLine();

        Patient patient = new Patient(patientId, name, age, gender, phone);
        patientService.addPatient(patient);
        System.out.println("Patient ID: " + patientId);
    }

    private void viewAllPatients() {
        List<Patient> patients = patientService.getAllPatients();

        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }

        System.out.println("\n=== ALL PATIENTS ===");
        System.out.printf("%-10s %-20s %-5s %-10s %-15s%n", "ID", "Name", "Age", "Gender", "Phone");
        System.out.println("---------------------------------------------------------------");

        for (Patient patient : patients) {
            System.out.printf("%-10s %-20s %-5d %-10s %-15s%n",
                    patient.getPatientId(),
                    patient.getName(),
                    patient.getAge(),
                    patient.getGender(),
                    patient.getPhone());
        }
    }

    private void viewDoctorSchedules() {
        List<String> doctorNames = scheduleService.getAllDoctorNames();

        if (doctorNames.isEmpty()) {
            System.out.println("No doctor schedules found.");
            return;
        }

        System.out.println("\n=== DOCTOR SCHEDULES ===");
        System.out.printf("%-20s %-50s%n", "Doctor Name", "Available Schedule");
        System.out.println("-----------------------------------------------------------------------");

        for (String doctorName : doctorNames) {
            String consolidatedSchedule = scheduleService.getConsolidatedScheduleForDoctor(doctorName);
            System.out.printf("%-20s %-50s%n", doctorName, consolidatedSchedule);
        }
    }

    private void createAppointment() {
        String appointmentId = appointmentService.generateAppointmentId();

        System.out.print("Enter patient ID: ");
        String patientId = scanner.nextLine();

        // Verify patient exists
        Patient patient = patientService.getPatientById(patientId);
        if (patient == null) {
            System.out.println("Patient not found!");
            return;
        }

        // Show available doctors with their schedules
        List<String> doctorNames = scheduleService.getAllDoctorNames();
        if (doctorNames.isEmpty()) {
            System.out.println("No doctors available!");
            return;
        }

        System.out.println("Available doctors and their schedules:");
        for (int i = 0; i < doctorNames.size(); i++) {
            String doctorName = doctorNames.get(i);
            List<DoctorSchedule> doctorSchedules = scheduleService.getSchedulesByDoctor(doctorName);
            
            System.out.print((i + 1) + ". " + doctorName + " - Available: ");
            for (DoctorSchedule schedule : doctorSchedules) {
                System.out.print(schedule.getAvailableDays() + " (" + schedule.getAvailableTime() + ") ");
            }
            System.out.println();
        }

        System.out.print("Select doctor (number): ");
        int doctorChoice = scanner.nextInt();
        scanner.nextLine(); // consume newline

        if (doctorChoice < 1 || doctorChoice > doctorNames.size()) {
            System.out.println("Invalid doctor selection!");
            return;
        }

        String doctorName = doctorNames.get(doctorChoice - 1);

        System.out.print("Enter appointment date (DD/MM/YYYY): ");
        String date = scanner.nextLine();

        // Validate date format and ensure it's not in the past
        if (!util.DateValidator.isValidDate(date)) {
            System.out.println("Invalid date format! Please use DD/MM/YYYY format.");
            return;
        }
        
        if (!util.DateValidator.isFutureDate(date)) {
            System.out.println("Cannot create appointment for past dates!");
            return;
        }

        Appointment appointment = new Appointment(appointmentId, patientId, doctorName, date);
        
        if (appointmentService.createAppointment(appointment)) {
            System.out.println("Appointment ID: " + appointmentId);
        } else {
            System.out.println("Failed to create appointment. Please try a different date or doctor.");
        }
    }

    private void generateBill() {
        String billId = billService.generateBillId();

        System.out.print("Enter patient ID: ");
        String patientId = scanner.nextLine();

        // Verify patient exists
        Patient patient = patientService.getPatientById(patientId);
        if (patient == null) {
            System.out.println("Patient not found!");
            return;
        }

        System.out.print("Enter bill amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // consume newline

        Bill bill = new Bill(billId, patientId, amount);
        billService.generateBill(bill);
        System.out.println("Bill ID: " + billId);
    }

    private void viewBillDetails() {
        System.out.print("Enter bill ID: ");
        String billId = scanner.nextLine();

        Bill bill = billService.getBillById(billId);
        if (bill == null) {
            System.out.println("Bill not found!");
            return;
        }

        Patient patient = patientService.getPatientById(bill.getPatientId());

        System.out.println("\n=== BILL DETAILS ===");
        System.out.println("Bill ID: " + bill.getBillId());
        System.out.println("Patient ID: " + bill.getPatientId());
        System.out.println("Patient Name: " + (patient != null ? patient.getName() : "Unknown"));
        System.out.println("Amount: $" + bill.getAmount());
    }
}