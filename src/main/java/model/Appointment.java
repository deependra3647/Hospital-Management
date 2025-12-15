package model;

public class Appointment {
    private String appointmentId;
    private String patientId;
    private String doctorName;
    private String date;

    public Appointment(String appointmentId, String patientId, String doctorName, String date) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorName = doctorName;
        this.date = date;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getDate() {
        return date;
    }

    @Override
    public String toString() {
        return appointmentId + "," + patientId + "," + doctorName + "," + date;
    }

    public static Appointment fromString(String line) {
        String[] parts = line.split(",");
        return new Appointment(parts[0], parts[1], parts[2], parts[3]);
    }
}