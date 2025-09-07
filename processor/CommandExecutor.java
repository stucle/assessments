package processor;

import enumeration.Command;
import enumeration.ErrorMessage;
import helper.CommandValidator;
import util.BillPaymentUtils;
import util.CommonUtils;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class CommandExecutor {

    private final BillPaymentSystem system;

    private CommandExecutor(BillPaymentSystem system) {
        this.system = system;
    }

    public static CommandExecutor of(BillPaymentSystem system) {
        return new CommandExecutor(system);
    }

    public CommandExecutor execute(String[] args) {
        Command command = CommonUtils.fromEnumName(args[0], Command.class);
        if (command == null) {
            System.out.println(ErrorMessage.UNKNOWN_COMMAND.getMessage() + ": " + args[0]);
            return this;
        }
        try {
            CommandValidator.ValidationResult validation;

            switch (command) {
                case CASH_IN:
                    validation = CommandValidator.validateCashIn(args);
                    if (!validation.isValid()) {
                        System.out.println(validation.getErrorMessage());
                        break;
                    }
                    double amount = Double.parseDouble(args[1]);
                    system.cashIn(amount);
                    break;

                case LIST_BILL:
                    system.listBills();
                    break;

                case PAY:
                    validation = CommandValidator.validatePay(args);
                    if (!validation.isValid()) {
                        System.out.println(validation.getErrorMessage());
                        break;
                    }

                    if (args.length == 2) {
                        int billId = Integer.parseInt(args[1]);
                        system.payBill(billId);
                    } else {
                        system.payMultipleBills(
                            IntStream.range(1, args.length)
                                .mapToObj(i -> Integer.parseInt(args[i]))
                                .collect(Collectors.toList()));
                    }
                    break;

                case DUE_DATE:
                    system.listBillsByDueDate();
                    break;

                case SCHEDULE:
                    validation = CommandValidator.validateSchedule(args);
                    if (!validation.isValid()) {
                        System.out.println(validation.getErrorMessage());
                        break;
                    }
                    int billId = Integer.parseInt(args[1]);
                    LocalDate date = BillPaymentUtils.parseDate(args[2]);
                    system.scheduleBill(billId, date);
                    break;

                case LIST_PAYMENT:
                    system.listPayments();
                    break;

                case SEARCH_BILL_BY_PROVIDER:
                    validation = CommandValidator.validateSearchByProvider(args);
                    if (!validation.isValid()) {
                        System.out.println(validation.getErrorMessage());
                        break;
                    }
                    system.searchBillsByProvider(args[1]);
                    break;

                case EXIT:
                    System.out.println("Good bye!");
                    break;

                default:
                    System.out.println(ErrorMessage.UNKNOWN_COMMAND.getMessage() + ": " + command.name());
                    break;
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return this;
    }

    public void processScheduledPayments() {
        system.scanScheduledPayments();
    }

}
