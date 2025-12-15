package service;

import model.Appointment;
import model.DoctorSchedule;
import storage.FileManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class AppointmentService {
    private static final String APPOINTMENTS_FILE = "appointments.txt";
    private DoctorScheduleService scheduleService;

    public AppointmentService() {
        this.scheduleService = new DoctorScheduleService();
    }

    public boolean createAppointment(Appointment appointment) {
        // Check if doctor is available on the requested date
        if (!isDoctorAvailable(appointment.getDoctorName(), appointment.getDate())) {
            System.out.println("Error: Doctor is not available on the requested date!");
            return false;
        }

        // Check for appointment conflicts
        if (hasAppointmentConflict(appointment)) {
            System.out.println("Error: Doctor already has an appointment on this date!");
            return false;
        }

        FileManager.appendToFile(APPOINTMENTS_FILE, appointment.toString());
        System.out.println("Appointment created successfully!");
        return true;
    }

    private boolean isDoctorAvailable(String doctorName, String appointmentDate) {
        List<DoctorSchedule> doctorSchedules = scheduleService.getSchedulesByDoctor(doctorName);
        
        if (doctorSchedules.isEmpty()) {
            return false; // Doctor has no schedule
        }

        String dayOfWeek = getDayOfWeek(appointmentDate);
        if (dayOfWeek == null) {
            return false; // Invalid date format
        }

        // Check if doctor works on this day
        for (DoctorSchedule schedule : doctorSchedules) {
            List<String> availableDays = parseDays(schedule.getAvailableDays());
            if (availableDays.contains(dayOfWeek.toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    private boolean hasAppointmentConflict(Appointment newAppointment) {
        List<Appointment> existingAppointments = getAppointmentsByDoctor(newAppointment.getDoctorName());
        
        for (Appointment existing : existingAppointments) {
            if (existing.getDate().equals(newAppointment.getDate())) {
                return true; // Same doctor, same date = conflict
            }
        }
        
        return false;
    }

    private String getDayOfWeek(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            Date date = sdf.parse(dateString);
            
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            
            String[] days = {"", "sun", "mon", "tue", "wed", "thu", "fri", "sat"};
            return days[calendar.get(Calendar.DAY_OF_WEEK)];
        } catch (ParseException e) {
            return null;
        }
    }

    private List<String> parseDays(String daysString) {
        List<String> days = new ArrayList<>();
        String[] dayArray = daysString.split(",");
        
        for (String day : dayArray) {
            String cleanDay = day.trim().toLowerCase();
            // Handle common abbreviations
            if (cleanDay.startsWith("mon")) days.add("mon");
            else if (cleanDay.startsWith("tue")) days.add("tue");
            else if (cleanDay.startsWith("wed")) days.add("wed");
            else if (cleanDay.startsWith("thu")) days.add("thu");
            else if (cleanDay.startsWith("fri")) days.add("fri");
            else if (cleanDay.startsWith("sat")) days.add("sat");
            else if (cleanDay.startsWith("sun")) days.add("sun");
        }
        
        return days;
    }

    public List<Appointment> getAllAppointments() {
        List<String> lines = FileManager.readFile(APPOINTMENTS_FILE);
        List<Appointment> appointments = new ArrayList<>();
        
        for (String line : lines) {
            appointments.add(Appointment.fromString(line));
        }
        
        return appointments;
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorName) {
        List<Appointment> allAppointments = getAllAppointments();
        List<Appointment> doctorAppointments = new ArrayList<>();
        
        for (Appointment appointment : allAppointments) {
            if (appointment.getDoctorName().equals(doctorName)) {
                doctorAppointments.add(appointment);
            }
        }
        
        return doctorAppointments;
    }

    public String generateAppointmentId() {
        List<Appointment> appointments = getAllAppointments();
        return "A" + String.format("%03d", appointments.size() + 1);
    }

    public int deleteAppointmentsByDoctor(String doctorName) {
        List<Appointment> allAppointments = getAllAppointments();
        List<String> updatedLines = new ArrayList<>();
        int deletedCount = 0;
        
        // Filter out all appointments for the specified doctor
        for (Appointment appointment : allAppointments) {
            if (!appointment.getDoctorName().equals(doctorName)) {
                updatedLines.add(appointment.toString());
            } else {
                deletedCount++;
            }
        }
        
        // Write the updated appointments back to file
        FileManager.writeFile(APPOINTMENTS_FILE, updatedLines);
        return deletedCount;
    }
}