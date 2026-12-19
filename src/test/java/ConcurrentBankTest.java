import org.example.BankAccount;
import org.example.ConcurrentBank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrentBankTest {

    @Test
    @DisplayName("операции deposit/withdraw")
    void testBasicDepositWithdraw() {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount acc = bank.createAccount(1000);

        assertEquals(1000L, acc.getBalance());

        acc.deposit(500);
        assertEquals(1500L, acc.getBalance());

        assertTrue(acc.withdraw(300));
        assertEquals(1200L, acc.getBalance());

        assertFalse(acc.withdraw(5000));
        assertEquals(1200L, acc.getBalance());
    }

    @Test
    @DisplayName("атомарный перевод между счетами")
    void testTransfer() {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount a = bank.createAccount(1000);
        BankAccount b = bank.createAccount(500);

        assertTrue(bank.transfer(a, b, 200));
        assertEquals(800L, a.getBalance());
        assertEquals(700L, b.getBalance());
        assertEquals(1500L, bank.getTotalBalance());
    }

    @Test
    @DisplayName("перевод при недостатке не меняет состояние")
    void testTransferInsufficientFunds() {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount a = bank.createAccount(100);
        BankAccount b = bank.createAccount(500);

        assertFalse(bank.transfer(a, b, 200));
        assertEquals(100L, a.getBalance());
        assertEquals(500L, b.getBalance());
    }

    @Test
    @DisplayName("перевод на тот же счёт -> no-op")
    void testTransferToSelf() {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount a = bank.createAccount(1000);

        assertTrue(bank.transfer(a, a, 500));
        assertEquals(1000L, a.getBalance());
    }

    @Test
    @DisplayName("0 и <0 суммы приводят к исключению")
    void testInvalidAmounts() {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount a = bank.createAccount(1000);
        BankAccount b = bank.createAccount(500);

        assertThrows(IllegalArgumentException.class, () -> a.deposit(0));
        assertThrows(IllegalArgumentException.class, () -> a.deposit(-1));
        assertThrows(IllegalArgumentException.class, () -> a.withdraw(0));
        assertThrows(IllegalArgumentException.class, () -> a.withdraw(-1));
        assertThrows(IllegalArgumentException.class, () -> bank.transfer(a, b, -5));
        assertThrows(IllegalArgumentException.class, () -> bank.createAccount(-100));
    }

    @Test
    @DisplayName("конкурентные deposit/withdraw без гонок")
    void testConcurrentDepositWithdraw() throws InterruptedException {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount acc = bank.createAccount(10_000);

        int threads = 10;
        int ops = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < ops; j++) {
                        acc.deposit(1);
                        acc.withdraw(1);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(30, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(10_000L, acc.getBalance());
    }

    @Test
    @DisplayName("конкурентные переводы сохраняют общий баланс")
    void testConcurrentTransfers() throws InterruptedException {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount a = bank.createAccount(10_000);
        BankAccount b = bank.createAccount(10_000);
        long expectedTotal = bank.getTotalBalance(); // 20_000

        int threads = 20;
        int opsPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            final int idx = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < opsPerThread; j++) {
                        if (idx % 2 == 0) {
                            bank.transfer(a, b, 1);
                        } else {
                            bank.transfer(b, a, 1);
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(30, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(expectedTotal, bank.getTotalBalance());
        assertEquals(expectedTotal, a.getBalance() + b.getBalance());
    }

    @Test
    @DisplayName("конкурентное пополнения")
    void testConcurrentDeposits() throws InterruptedException {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount acc = bank.createAccount(0);

        int threads = 10;
        int ops = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < ops; j++) {
                        acc.deposit(1);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(30, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(10_000L, acc.getBalance());
        assertEquals(10_000L, bank.getTotalBalance());
    }

    @Test
    @DisplayName("много счетов и конкурентные переводы")
    void testMultipleAccounts() throws InterruptedException {
        ConcurrentBank bank = new ConcurrentBank();
        int numAccounts = 5;
        BankAccount[] accounts = new BankAccount[numAccounts];
        for (int i = 0; i < numAccounts; i++) {
            accounts[i] = bank.createAccount(1000);
        }
        long expectedTotal = 1000L * numAccounts;

        int threads = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            final int idx = i;
            executor.submit(() -> {
                try {
                    Random rnd = new Random(idx);
                    for (int j = 0; j < 500; j++) {
                        int from = rnd.nextInt(numAccounts);
                        int to = rnd.nextInt(numAccounts);
                        bank.transfer(accounts[from], accounts[to], 1);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(30, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(expectedTotal, bank.getTotalBalance());
    }

    @Test
    @DisplayName("getTotalBalance не читает полу-состояние перевода")
    void testTotalBalanceConsistencyUnderLoad() throws InterruptedException {
        ConcurrentBank bank = new ConcurrentBank();
        BankAccount a = bank.createAccount(50_000);
        BankAccount b = bank.createAccount(50_000);
        final long expectedTotal = 100_000L;

        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch latch = new CountDownLatch(8);

        // 4 потока переводят туда-сюда
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < 2_000; j++) {
                        if (idx % 2 == 0) bank.transfer(a, b, 1);
                        else              bank.transfer(b, a, 1);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        // 4 потока постоянно читают total
        for (int i = 0; i < 4; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < 2_000; j++) {
                        long t = bank.getTotalBalance();
                        assertEquals(expectedTotal, t,
                                "общий баланс не должен быть противоречивым");
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        assertTrue(latch.await(60, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(expectedTotal, bank.getTotalBalance());
    }
}