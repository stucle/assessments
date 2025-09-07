package helper;

import model.Bill;

import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;

public class Initial {

    public static void initializeSampleBill(ConcurrentHashMap<String, Bill> bills) {
        // Add sample bills
        Bill bill1 = new Bill(1, "ELECTRIC", 200000, LocalDate.of(2020, 10, 25), "EVN HCMC");
        Bill bill2 = new Bill(2, "WATER", 175000, LocalDate.of(2020, 10, 30), "SAVACO HCMC");
        Bill bill3 = new Bill(3, "INTERNET", 800000, LocalDate.of(2020, 11, 30), "VNPT");

        bills.put(bill1.getKey(), bill1);
        bills.put(bill2.getKey(), bill2);
        bills.put(bill3.getKey(), bill3);
    }

}
