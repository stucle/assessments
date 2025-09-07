import enumeration.ErrorMessage;
import helper.Initial;
import processor.BillPaymentSystem;
import processor.CommandExecutor;

public class Main {

    private static boolean firstValidate(String[] args) {
        if (args.length == 0) {
            System.out.println(ErrorMessage.MISSING_ARGUMENTS.getMessage());
            System.out.println("Good bye!");
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
        if (!firstValidate(args)) {
            return;
        }
        BillPaymentSystem system = new BillPaymentSystem();
        Initial.initializeSampleBill(system.getBills());
        CommandExecutor.of(system)
            .execute(args)
            .processScheduledPayments();
    }

}