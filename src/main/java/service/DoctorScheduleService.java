package service;

import model.DoctorSchedule;
import storage.FileManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DoctorScheduleService {
    private static final String SCHEDULE_FILE = "doctor_schedule.txt";

    public boolean addDoctorSchedule(DoctorSchedule schedule) {
        if (hasScheduleConflict(schedule)) {
            System.out.println("Error: Schedule conflict detected! Doctor already has overlapping schedule.");
            return false;
        }
        
        FileManager.appendToFile(SCHEDULE_FILE, schedule.toString());
        System.out.println("Doctor schedule added successfully!");
        return true;
    }

    private boolean hasScheduleConflict(DoctorSchedule newSchedule) {
        List<DoctorSchedule> existingSchedules = getSchedulesByDoctor(newSchedule.getDoctorName());
        
        for (DoctorSchedule existing : existingSchedules) {
            if (hasTimeOverlap(newSchedule, existing)) {
                return true;
            }
        }
        
        return false;
    }

    private boolean hasTimeOverlap(DoctorSchedule schedule1, DoctorSchedule schedule2) {
        // Check if days overlap
        List<String> days1 = parseDays(schedule1.getAvailableDays());
        List<String> days2 = parseDays(schedule2.getAvailableDays());
        
        boolean dayOverlap = false;
        for (String day : days1) {
            if (days2.contains(day)) {
                dayOverlap = true;
                break;
            }
        }
        
        if (!dayOverlap) {
            return false; // No day overlap, so no conflict
        }
        
        // If days overlap, check time overlap
        return hasTimeRangeOverlap(schedule1.getAvailableTime(), schedule2.getAvailableTime());
    }

    private List<String> parseDays(String daysString) {
        List<String> days = new ArrayList<>();
        String[] dayArray = daysString.split(",");
        
        for (String day : dayArray) {
            days.add(day.trim().toLowerCase());
        }
        
        return days;
    }

    private boolean hasTimeRangeOverlap(String time1, String time2) {
        try {
            int[] range1 = parseTimeRange(time1);
            int[] range2 = parseTimeRange(time2);
            
            // Check if ranges overlap: start1 < end2 && start2 < end1
            return range1[0] < range2[1] && range2[0] < range1[1];
        } catch (Exception e) {
            // If parsing fails, assume no overlap to be safe
            return false;
        }
    }

    private int[] parseTimeRange(String timeRange) {
        // Parse time range like "9AM-5PM" or "10:00-14:00"
        String[] parts = timeRange.split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid time range format");
        }
        
        int startTime = parseTime(parts[0].trim());
        int endTime = parseTime(parts[1].trim());
        
        return new int[]{startTime, endTime};
    }

    private int parseTime(String time) {
        // Convert time to minutes from midnight for easy comparison
        time = time.toUpperCase().trim();
        
        boolean isPM = time.contains("PM");
        boolean isAM = time.contains("AM");
        
        // Remove AM/PM
        time = time.replace("AM", "").replace("PM", "").trim();
        
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        
        // Convert to 24-hour format
        if (isPM && hours != 12) {
            hours += 12;
        } else if (isAM && hours == 12) {
            hours = 0;
        }
        
        return hours * 60 + minutes; // Return total minutes from midnight
    }

    public List<DoctorSchedule> getAllSchedules() {
        List<String> lines = FileManager.readFile(SCHEDULE_FILE);
        List<DoctorSchedule> schedules = new ArrayList<>();
        
        for (String line : lines) {
            schedules.add(DoctorSchedule.fromString(line));
        }
        
        return schedules;
    }

    public List<DoctorSchedule> getSchedulesByDoctor(String doctorName) {
        List<DoctorSchedule> allSchedules = getAllSchedules();
        List<DoctorSchedule> doctorSchedules = new ArrayList<>();
        
        for (DoctorSchedule schedule : allSchedules) {
            if (schedule.getDoctorName().equals(doctorName)) {
                doctorSchedules.add(schedule);
            }
        }
        
        return doctorSchedules;
    }

    public List<String> getAllDoctorNames() {
        List<DoctorSchedule> schedules = getAllSchedules();
        List<String> doctorNames = new ArrayList<>();
        
        for (DoctorSchedule schedule : schedules) {
            if (!doctorNames.contains(schedule.getDoctorName())) {
                doctorNames.add(schedule.getDoctorName());
            }
        }
        
        return doctorNames;
    }

    public String getConsolidatedScheduleForDoctor(String doctorName) {
        List<DoctorSchedule> doctorSchedules = getSchedulesByDoctor(doctorName);
        
        if (doctorSchedules.isEmpty()) {
            return "No schedule available";
        }
        
        StringBuilder consolidated = new StringBuilder();
        for (int i = 0; i < doctorSchedules.size(); i++) {
            DoctorSchedule schedule = doctorSchedules.get(i);
            consolidated.append(schedule.getAvailableDays())
                      .append(" (")
                      .append(schedule.getAvailableTime())
                      .append(")");
            
            if (i < doctorSchedules.size() - 1) {
                consolidated.append(", ");
            }
        }
        
        return consolidated.toString();
    }

    public boolean deleteDoctor(String doctorName) {
        List<DoctorSchedule> allSchedules = getAllSchedules();
        List<String> updatedLines = new ArrayList<>();
        boolean doctorFound = false;
        
        // Filter out all schedules for the specified doctor
        for (DoctorSchedule schedule : allSchedules) {
            if (!schedule.getDoctorName().equals(doctorName)) {
                updatedLines.add(schedule.toString());
            } else {
                doctorFound = true;
            }
        }
        
        if (!doctorFound) {
            return false; // Doctor not found
        }
        
        // Write the updated schedules back to file
        FileManager.writeFile(SCHEDULE_FILE, updatedLines);
        return true;
    }

    public boolean doctorExists(String doctorName) {
        List<String> doctorNames = getAllDoctorNames();
        return doctorNames.contains(doctorName);
    }
}