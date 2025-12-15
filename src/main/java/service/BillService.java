package service;

import model.Bill;
import storage.FileManager;

import java.util.ArrayList;
import java.util.List;

public class BillService {
    private static final String BILLS_FILE = "bills.txt";

    public void generateBill(Bill bill) {
        FileManager.appendToFile(BILLS_FILE, bill.toString());
        System.out.println("Bill generated successfully!");
    }

    public List<Bill> getAllBills() {
        List<String> lines = FileManager.readFile(BILLS_FILE);
        List<Bill> bills = new ArrayList<>();
        
        for (String line : lines) {
            bills.add(Bill.fromString(line));
        }
        
        return bills;
    }

    public Bill getBillById(String billId) {
        List<Bill> bills = getAllBills();
        
        for (Bill bill : bills) {
            if (bill.getBillId().equals(billId)) {
                return bill;
            }
        }
        
        return null;
    }

    public String generateBillId() {
        List<Bill> bills = getAllBills();
        return "B" + String.format("%03d", bills.size() + 1);
    }
}