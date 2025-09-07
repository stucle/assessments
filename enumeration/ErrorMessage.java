package enumeration;

public enum ErrorMessage {

    BILL_NOT_FOUND("Sorry! Not found a bill with such id"),
    INSUFFICIENT_FUNDS("Sorry! Not enough fund to proceed with payment."),
    BILL_ALREADY_PAID("Bill is already paid"),
    INVALID_AMOUNT("Invalid amount provided"),
    INVALID_DATE_FORMAT("Invalid date format. Use dd/MM/yyyy"),
    UNKNOWN_COMMAND("Unknown command"),
    MISSING_ARGUMENTS("Missing required arguments"),
    INVALID_BILL_ID("Invalid bill ID provided");

    private final String message;

    ErrorMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

}