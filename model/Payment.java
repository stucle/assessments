package model;

import enumeration.State;
import util.BillPaymentUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Payment {

    private int id;
    private double amount;
    private LocalDate paymentDate;
    private State state;
    private int billId;
    private String key;

    public Payment(int id, double amount, LocalDate paymentDate, State state, int billId) {
        this.id = id;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.state = state;
        this.billId = billId;
        this.key = BillPaymentUtils.generatePaymentKey(id, billId);
    }

    // Getters
    public int getId() { return id; }
    public double getAmount() { return amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public State getState() { return state; }
    public int getBillId() { return billId; }
    public void setState(State state) { this.state = state; }

    public String getKey() {
        return key;
    }

    public boolean isProcessed() {
        return State.PROCESSED.equals(state);
    }

    public boolean isPending() {
        return State.PENDING.equals(state);
    }

    public void markAsProcessed() {
        this.state = State.PROCESSED;
    }

    public boolean isScheduledFor(LocalDate date) {
        return paymentDate.equals(date);
    }

    public boolean isDue(LocalDate now) {
        return !paymentDate.isAfter(now);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return String.format("%-8d %-8.0f %-12s %-12s %d",
            id, amount, paymentDate.format(formatter), state, billId);
    }

}