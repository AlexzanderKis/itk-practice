package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentBank {

    private final Map<Integer, BankAccount> accounts = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(0);

    public BankAccount createAccount(long initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        int id = idGenerator.incrementAndGet();
        BankAccount account = new BankAccount(id, initialBalance);
        accounts.put(id, account);
        return account;
    }

    public boolean transfer(BankAccount from, BankAccount to, long amount) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Accounts must not be null");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if (from == to) {
            return true;
        }

        // захватываем блокировки в детерминированном порядке
        // (по возрастанию id) тобы без deadlock
        BankAccount first  = from.getId() < to.getId() ? from : to;
        BankAccount second = from.getId() < to.getId() ? to : from;

        first.getLock().lock();
        try {
            second.getLock().lock();
            try {
                if (!from.withdrawUnsafe(amount)) {
                    return false;  // при недостаточных средствах состояние не меняется
                }
                to.depositUnsafe(amount);
                return true;
            } finally {
                second.getLock().unlock();
            }
        } finally {
            first.getLock().unlock();
        }
    }

    public long getTotalBalance() {
        // снимок списка счетов;
        // блокируем все в том же порядке, что и transfer
        // это гарантирует атомарное чтение и отсутствие deadlock
        List<BankAccount> snapshot = new ArrayList<>(accounts.values());
        snapshot.sort(Comparator.comparingInt(BankAccount::getId));

        for (BankAccount account : snapshot) {
            account.getLock().lock();
        }
        try {
            long total = 0;
            for (BankAccount account : snapshot) {
                total += account.getBalanceUnsafe();
            }
            return total;
        } finally {
            for (int i = snapshot.size() - 1; i >= 0; i--) {
                snapshot.get(i).getLock().unlock();
            }
        }
    }
}