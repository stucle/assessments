package model;

import java.util.concurrent.atomic.AtomicReference;

public class Account {

    private final AtomicReference<Double> balance;

    public Account() {
        this.balance = new AtomicReference<>(0.0);
    }

    public double getBalance() {
        return balance.get();
    }

    public void deposit(double amount) {
        balance.updateAndGet(current -> current + amount);
    }

    public synchronized boolean deductFunds(double amount) {
        double current = balance.get();
        if (current >= amount) {
            balance.set(current - amount);
            return true;
        }
        return false;
    }

}