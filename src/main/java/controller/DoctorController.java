package controller;

import model.Appointment;
import model.DoctorSchedule;
import model.Patient;
import service.AppointmentService;
import service.DoctorScheduleService;
import service.PatientService;

import java.util.List;
import java.util.Scanner;

public class DoctorController {
    private DoctorScheduleService scheduleService;
    private AppointmentService appointmentService;
    private PatientService patientService;
    private Scanner scanner;
    private String doctorName;

    public DoctorController(String doctorName) {
        this.scheduleService = new DoctorScheduleService();
        this.appointmentService = new AppointmentService();
        this.patientService = new PatientService();
        this.scanner = new Scanner(System.in);
        this.doctorName = doctorName;
    }

    public void showDoctorMenu() {
        while (true) {
            System.out.println("\n=== DOCTOR DASHBOARD ===");
            System.out.println("Welcome, Dr. " + doctorName);
            System.out.println("1. View My Schedule");
            System.out.println("2. View My Appointments");
            System.out.println("3. Logout");
            System.out.print("Choose option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    viewMySchedule();
                    break;
                case 2:
                    viewMyAppointments();
                    break;
                case 3:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private void viewMySchedule() {
        List<DoctorSchedule> mySchedules = scheduleService.getSchedulesByDoctor(doctorName);

        if (mySchedules.isEmpty()) {
            System.out.println("No schedule found for you.");
            return;
        }

        System.out.println("\n=== MY SCHEDULE ===");
        System.out.printf("%-20s %-15s%n", "Available Days", "Available Time");
        System.out.println("------------------------------------");

        for (DoctorSchedule schedule : mySchedules) {
            System.out.printf("%-20s %-15s%n",
                    schedule.getAvailableDays(),
                    schedule.getAvailableTime());
        }
    }

    private void viewMyAppointments() {
        List<Appointment> myAppointments = appointmentService.getAppointmentsByDoctor(doctorName);

        if (myAppointments.isEmpty()) {
            System.out.println("No appointments found for you.");
            return;
        }

        System.out.println("\n=== MY APPOINTMENTS ===");
        System.out.printf("%-15s %-12s %-20s %-12s%n", "Appointment ID", "Patient ID", "Patient Name", "Date");
        System.out.println("---------------------------------------------------------------");

        for (Appointment appointment : myAppointments) {
            Patient patient = patientService.getPatientById(appointment.getPatientId());
            String patientName = patient != null ? patient.getName() : "Unknown";

            System.out.printf("%-15s %-12s %-20s %-12s%n",
                    appointment.getAppointmentId(),
                    appointment.getPatientId(),
                    patientName,
                    appointment.getDate());
        }
    }
}