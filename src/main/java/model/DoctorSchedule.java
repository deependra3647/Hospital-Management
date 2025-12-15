package model;

public class DoctorSchedule {
    private String doctorName;
    private String availableDays;
    private String availableTime;

    public DoctorSchedule(String doctorName, String availableDays, String availableTime) {
        this.doctorName = doctorName;
        this.availableDays = availableDays;
        this.availableTime = availableTime;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getAvailableDays() {
        return availableDays;
    }

    public String getAvailableTime() {
        return availableTime;
    }

    @Override
    public String toString() {
        return doctorName + "," + availableDays + "," + availableTime;
    }

    public static DoctorSchedule fromString(String line) {
        String[] parts = line.split(",");
        return new DoctorSchedule(parts[0], parts[1], parts[2]);
    }
}