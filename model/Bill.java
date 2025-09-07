package model;

import enumeration.State;
import util.BillPaymentUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Bill {

    private int id;
    private String type;
    private double amount;
    private LocalDate dueDate;
    private State state = State.NOT_PAID;
    private String provider;
    private String key;

    public Bill(int id, String type, double amount, LocalDate dueDate, String provider) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.dueDate = dueDate;
        this.provider = provider;
        this.key = BillPaymentUtils.generateBillKey(id, provider, type);
    }

    // Getters and setters
    public int getId() { return id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public State getState() { return state; }
    public void setState(State state) { this.state = state; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    // Business logic methods
    public boolean canBePaid() {
        return State.NOT_PAID.equals(this.state);
    }

    public boolean isPaid() {
        return State.PROCESSED.equals(this.state);
    }

    public boolean isPending() {
        return State.PENDING.equals(this.state);
    }

    public void markAsPaid() {
        this.state = State.PROCESSED;
    }

    public void markAsPending() {
        this.state = State.PENDING;
    }

    public boolean isOverdue() {
        return LocalDate.now().isAfter(dueDate) && canBePaid();
    }

    public long getDaysUntilDue() {
        return LocalDate.now().until(dueDate).getDays();
    }

    public String getKey() {
        return key;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return String.format("%-8d %-12s %-8.0f %-12s %-12s %s",
            id, type, amount, dueDate.format(formatter), state, provider);
    }

}