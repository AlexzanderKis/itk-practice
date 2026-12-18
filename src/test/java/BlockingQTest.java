import org.example.BlockingQ;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class BlockingQTest {

    @Test
    void enqueueAndDequeue_singleElement() throws InterruptedException {
        BlockingQ<String> q = new BlockingQ<>(3);
        q.enqueue("hello");

        assertEquals(1, q.size());
        assertEquals("hello", q.dequeue());
        assertEquals(0, q.size());
    }

    @Test
    void enqueue_dequeue_preservesFIFO() throws InterruptedException {
        BlockingQ<Integer> q = new BlockingQ<>(5);
        for (int i = 1; i <= 5; i++) q.enqueue(i);

        for (int i = 1; i <= 5; i++) {
            assertEquals(i, q.dequeue());
        }
    }

    @Test
    void constructor_rejectsNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new BlockingQ<>(0));
        assertThrows(IllegalArgumentException.class, () -> new BlockingQ<>(-1));
    }

    @Test
    void dequeue_blocksUntilElementAppears() throws Exception {
        BlockingQ<String> q = new BlockingQ<>(2);

        // потребитель стартует первым и должен заблокироваться
        Future<String> consumer = Executors.newSingleThreadExecutor().submit(q::dequeue);

        Thread.sleep(150);
        assertFalse(consumer.isDone(), "dequeue должен блокироваться на пустой очереди");

        // кладём элемент и потребитель должен разблокироваться
        q.enqueue("item");
        assertEquals("item", consumer.get(2, TimeUnit.SECONDS));
    }

    @Test
    void enqueue_blocksWhenFull_andUnblocksAfterDequeue() throws Exception {
        BlockingQ<Integer> q = new BlockingQ<>(2);
        q.enqueue(1);
        q.enqueue(2);

        Future<?> producer = Executors.newSingleThreadExecutor().submit(() -> {
            try {
                q.enqueue(3);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread.sleep(150);
        assertFalse(producer.isDone(), "enqueue должен блокироваться на полной очереди");
        assertEquals(2, q.size());

        // освобождаем место и производитель должен разблокироваться
        assertEquals(1, q.dequeue());
        producer.get(2, TimeUnit.SECONDS);
        assertEquals(2, q.size()); // снова заполнена: {2, 3}
    }
    @Test

    void producerConsumer_manyItems_noLostItems() throws Exception {
        final int items      = 10_000;
        final int producers  = 4;
        final int consumers  = 4;
        final int perProducer = items / producers;   // 2500
        final int perConsumer = items / consumers;   // 2500

        BlockingQ<Integer> q = new BlockingQ<>(100);

        ExecutorService pool = Executors.newFixedThreadPool(producers + consumers);
        List<Future<?>> futures = new ArrayList<>();
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger totalConsumed = new AtomicInteger();

        // производители отправляют свой фиксированный кусок
        for (int p = 0; p < producers; p++) {
            final int base = p * perProducer;
            futures.add(pool.submit(() -> {
                start.await();
                try {
                    for (int j = 0; j < perProducer; j++) {
                        q.enqueue(base + j);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return null;
            }));
        }

        // потребители забирают ровно perConsumer элементов
        for (int c = 0; c < consumers; c++) {
            futures.add(pool.submit(() -> {
                start.await();
                try {
                    for (int j = 0; j < perConsumer; j++) {
                        q.dequeue();
                        totalConsumed.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return null;
            }));
        }

        start.countDown();
        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        pool.shutdownNow();

        assertEquals(items, totalConsumed.get(), "должно быть разобрано ровно items элементов");
        assertEquals(0, q.size(), "очередь должна быть пуста после завершения");
    }
    @Test
    void multipleConsumers_doNotDuplicateElements() throws Exception {
        BlockingQ<Integer> q = new BlockingQ<>(50);
        int total = 200;

        ExecutorService consumers = Executors.newFixedThreadPool(5);
        List<Future<List<Integer>>> futures = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            futures.add(consumers.submit(() -> {
                List<Integer> local = new ArrayList<>();
                try {
                    for (int j = 0; j < total / 5; j++) {
                        local.add(q.dequeue());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return local;
            }));
        }

        for (int i = 0; i < total; i++) {
            q.enqueue(i);
        }

        List<Integer> all = new ArrayList<>();
        for (Future<List<Integer>> f : futures) all.addAll(f.get(5, TimeUnit.SECONDS));
        consumers.shutdownNow();

        assertEquals(total, all.size());
        assertEquals(total, all.stream().distinct().count(), "дубликаты недопустимы");
    }
}