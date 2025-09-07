package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class BillPaymentUtils {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }

    public static LocalDate parseDate(String dateStr) throws DateTimeParseException {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }

    public static String formatBillHeader() {
        return "Bill No.\tType\tAmount\tDue Date\tState\tPROVIDER";
    }

    public static String formatPaymentHeader() {
        return "No.\tAmount\tPayment Date\tState\tBill Id";
    }

    public static String generateBillKey(int id, String provider, String type) {
        return String.format("%s_%s_%d", provider.replaceAll("\\s+", "_"), type, id);
    }

    public static String generatePaymentKey(int id, int billId) {
        return String.format("PAY_%d_BILL_%d", id, billId);
    }

    public static boolean isValidAmount(double amount) {
        return amount > 0;
    }

}
