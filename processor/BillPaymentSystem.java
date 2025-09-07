package processor;

import enumeration.ErrorMessage;
import enumeration.State;
import model.Account;
import model.Bill;
import model.Payment;
import model.ScheduledPayment;
import util.BillPaymentUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class BillPaymentSystem {

    private Account account;
    private ConcurrentHashMap<String, Bill> bills;
    private ConcurrentHashMap<String, Payment> payments;
    private CopyOnWriteArrayList<ScheduledPayment> scheduledPayments;
    private int nextBillId;
    private int nextPaymentId;

    public BillPaymentSystem() {
        this.account = new Account();
        this.bills = new ConcurrentHashMap<>();
        this.payments = new ConcurrentHashMap<>();
        this.scheduledPayments = new CopyOnWriteArrayList<>();
    }

    public ConcurrentHashMap<String, Bill> getBills() {
        return this.bills;
    }

    public void cashIn(double amount) {
        account.deposit(amount);
        System.out.printf("Your available balance: %.0f%n", account.getBalance());
    }

    public void listBills() {
        System.out.println(BillPaymentUtils.formatBillHeader());
        bills.values().stream()
            .sorted(Comparator.comparing(Bill::getId))
            .forEach(System.out::println);
    }

    private Optional<Bill> findBillById(int billId) {
        return bills.values().stream()
            .filter(bill -> bill.getId() == billId)
            .findFirst();
    }

    public void payBill(int billId) {
        findBillById(billId).ifPresentOrElse(
            bill -> {
                if (bill.isPaid()) {
                    System.out.println(ErrorMessage.BILL_ALREADY_PAID);
                    return;
                }
                if (!account.deductFunds(bill.getAmount())) {
                    System.out.println(ErrorMessage.INSUFFICIENT_FUNDS);
                    return;
                }
                bill.markAsPaid();
                Payment payment = new Payment(
                    billId,
                    bill.getAmount(),
                    LocalDate.now(),
                    State.PROCESSED,
                    billId);
                payments.put(payment.getKey(), payment);

                System.out.printf("Payment has been completed for Bill with id %d.%n", billId);
                System.out.printf("Your current balance is: %.0f%n", account.getBalance());
            },
            () -> System.out.println(ErrorMessage.BILL_NOT_FOUND));
    }

    public void payMultipleBills(List<Integer> billIds) {
        double[] balance = { account.getBalance() };
        int[] paymentCount = { 0 };

        billIds.stream()
            .map(this::findBillById)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .filter(Bill::canBePaid)
            .takeWhile(bill -> balance[0] >= bill.getAmount())
            .forEach(bill -> {
                double amount = bill.getAmount();
                account.deductFunds(amount);
                balance[0] -= amount;
                bill.markAsPaid();

                Payment payment = new Payment(
                    bill.getId(),
                    amount,
                    LocalDate.now(),
                    State.PROCESSED,
                    bill.getId());
                payments.put(payment.getKey(), payment);
                paymentCount[0]++;
            });

        if (paymentCount[0] > 0) {
            System.out.printf("Payment has been completed for %d bills.%n", paymentCount[0]);
            System.out.printf("Your current balance is: %.0f%n", balance[0]);
        } else {
            System.out.println(ErrorMessage.INSUFFICIENT_FUNDS);
        }
    }

    public void listBillsByDueDate() {
        System.out.println(BillPaymentUtils.formatBillHeader());
        bills.values().stream()
            .filter(Bill::canBePaid)
            .forEach(System.out::println);
    }

    public void scheduleBill(int billId, LocalDate date) {
        findBillById(billId).ifPresentOrElse(
            bill -> {
                bill.markAsPending();
                scheduledPayments.add(new ScheduledPayment(billId, date));
                Payment payment = new Payment(
                    billId,
                    bill.getAmount(),
                    date,
                    State.PENDING,
                    billId);
                payments.put(payment.getKey(), payment);
                System.out.printf("Payment for bill id %d is scheduled on %s%n",
                    billId, BillPaymentUtils.formatDate(date));
            },
            () -> System.out.println(ErrorMessage.BILL_NOT_FOUND));
    }

    public void listPayments() {
        System.out.println(BillPaymentUtils.formatPaymentHeader());
        payments.values().forEach(System.out::println);
    }

    public void searchBillsByProvider(String provider) {
        System.out.println(BillPaymentUtils.formatBillHeader());
        bills.values().stream()
            .filter(bill -> bill.getProvider().equalsIgnoreCase(provider))
            .forEach(System.out::println);
    }

    public void scanScheduledPayments() {
        LocalDate today = LocalDate.now();
        scheduledPayments.stream()
            .filter(scheduled -> scheduled.isDue(today))
            .forEach(scheduled -> {
                findBillById(scheduled.getBillId()).ifPresent(bill -> {
                    if (bill.isPending() && account.deductFunds(bill.getAmount())) {
                        bill.markAsPaid();
                        payments.values().stream()
                            .filter(p -> p.getBillId() == scheduled.getBillId() && p.isPending())
                            .findFirst()
                            .ifPresent(Payment::markAsProcessed);
                    }
                    scheduledPayments.remove(scheduled);
                });
            });
    }

}
