package org.example;

import java.util.concurrent.locks.ReentrantLock;

public class BankAccount {

    private final int id;
    private long balance;
    private final ReentrantLock lock = new ReentrantLock();

    BankAccount(int id, long initialBalance) {
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("сумма пополнения должна быть положительной");
        }
        lock.lock();
        try {
            depositUnsafe(amount);
        } finally {
            lock.unlock();
        }
    }

    public boolean withdraw(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("сумма снятия должна быть положительной");
        }
        lock.lock();
        try {
            return withdrawUnsafe(amount);
        } finally {
            lock.unlock();
        }
    }

    public long getBalance() {
        lock.lock();
        try {
            return getBalanceUnsafe();
        } finally {
            lock.unlock();
        }
    }

    ReentrantLock getLock() {
        return lock;
    }

    // методы, которые вызываются только с уже захваченным lock
    long getBalanceUnsafe() {
        return balance;
    }

    void depositUnsafe(long amount) {
        balance += amount;
    }

    boolean withdrawUnsafe(long amount) {
        if (balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }
}
