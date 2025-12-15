package model;

public class Patient {
    private String patientId;
    private String name;
    private int age;
    private String gender;
    private String phone;

    public Patient(String patientId, String name, int age, String gender, String phone) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return patientId + "," + name + "," + age + "," + gender + "," + phone;
    }

    public static Patient fromString(String line) {
        String[] parts = line.split(",");
        return new Patient(parts[0], parts[1], Integer.parseInt(parts[2]), parts[3], parts[4]);
    }
}