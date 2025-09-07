package helper;

import enumeration.ErrorMessage;
import util.BillPaymentUtils;

import java.time.format.DateTimeParseException;

public class CommandValidator {

    public static class ValidationResult {

        private final boolean valid;
        private final String errorMessage;

        public ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }

        public static ValidationResult success() {
            return new ValidationResult(true, "");
        }

        public static ValidationResult error(String message) {
            return new ValidationResult(false, message);
        }

    }


    public static ValidationResult validateCashIn(String[] args) {
        if (args.length != 2) {
            return ValidationResult.error("Usage: CASH_IN <amount>");
        }

        try {
            double amount = Double.parseDouble(args[1]);
            if (!BillPaymentUtils.isValidAmount(amount)) {
                return ValidationResult.error(ErrorMessage.INVALID_AMOUNT.getMessage());
            }
        } catch (NumberFormatException e) {
            return ValidationResult.error(ErrorMessage.INVALID_AMOUNT.getMessage());
        }

        return ValidationResult.success();
    }

    public static ValidationResult validatePay(String[] args) {
        if (args.length < 2) {
            return ValidationResult.error("Usage: PAY <bill_id> [bill_id2] [bill_id3] ...");
        }
        return ValidationResult.success();
    }

    public static ValidationResult validateSchedule(String[] args) {
        if (args.length != 3) {
            return ValidationResult.error("Usage: SCHEDULE <bill_id> <date(dd/MM/yyyy)>");
        }
        try {
            BillPaymentUtils.parseDate(args[2]);
        } catch (NumberFormatException e) {
            return ValidationResult.error(ErrorMessage.INVALID_BILL_ID.getMessage());
        } catch (DateTimeParseException e) {
            return ValidationResult.error(ErrorMessage.INVALID_DATE_FORMAT.getMessage());
        }

        return ValidationResult.success();
    }

    public static ValidationResult validateSearchByProvider(String[] args) {
        if (args.length != 2) {
            return ValidationResult.error("Usage: SEARCH_BILL_BY_PROVIDER <provider>");
        }

        if (args[1].trim().isEmpty()) {
            return ValidationResult.error("Provider name cannot be empty");
        }

        return ValidationResult.success();
    }

}
