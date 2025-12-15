package service;

import model.Patient;
import storage.FileManager;

import java.util.ArrayList;
import java.util.List;

public class PatientService {
    private static final String PATIENTS_FILE = "patients.txt";

    public void addPatient(Patient patient) {
        FileManager.appendToFile(PATIENTS_FILE, patient.toString());
        System.out.println("Patient added successfully!");
    }

    public List<Patient> getAllPatients() {
        List<String> lines = FileManager.readFile(PATIENTS_FILE);
        List<Patient> patients = new ArrayList<>();
        
        for (String line : lines) {
            patients.add(Patient.fromString(line));
        }
        
        return patients;
    }

    public Patient getPatientById(String patientId) {
        List<Patient> patients = getAllPatients();
        
        for (Patient patient : patients) {
            if (patient.getPatientId().equals(patientId)) {
                return patient;
            }
        }
        
        return null;
    }

    public String generatePatientId() {
        List<Patient> patients = getAllPatients();
        return "P" + String.format("%03d", patients.size() + 1);
    }
}