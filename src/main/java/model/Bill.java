package model;

public class Bill {
    private String billId;
    private String patientId;
    private double amount;

    public Bill(String billId, String patientId, double amount) {
        this.billId = billId;
        this.patientId = patientId;
        this.amount = amount;
    }

    public String getBillId() {
        return billId;
    }

    public String getPatientId() {
        return patientId;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return billId + "," + patientId + "," + amount;
    }

    public static Bill fromString(String line) {
        String[] parts = line.split(",");
        return new Bill(parts[0], parts[1], Double.parseDouble(parts[2]));
    }
}