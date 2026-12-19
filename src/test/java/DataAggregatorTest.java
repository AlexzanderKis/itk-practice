import org.example.DataAggregator;
import org.example.ProductInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataAggregatorTest {

    // успех
    @Test
    void aggregateProductInfo_success_returnsAllFields() {
        DataAggregator aggregator = new DataAggregator() {
            @Override
            protected double fetchPrice(String p) {
                return 899.99;
            }

            @Override
            protected String fetchDescription(String p) {
                return "Отличный ноутбук";
            }

            @Override
            protected double fetchRating(String p) {
                return 4.7;
            }
        };

        ProductInfo info = aggregator.aggregateProductInfo("Ноутбук");

        assertEquals("Ноутбук", info.name());
        assertEquals(899.99, info.price(), 0.001);
        assertEquals("Отличный ноутбук", info.description());
        assertEquals(4.7, info.rating(), 0.001);
    }

    // не успех
    @Test
    void aggregateProductInfo_priceFails_usesDefaultPrice() {
        DataAggregator aggregator = new DataAggregator() {
            @Override
            protected double fetchPrice(String p) {
                throw new RuntimeException("price down");
            }

            @Override
            protected String fetchDescription(String p) {
                return "Описание";
            }

            @Override
            protected double fetchRating(String p) {
                return 4.7;
            }
        };

        ProductInfo info = aggregator.aggregateProductInfo("Ноутбук");

        assertEquals(0.0, info.price(), 0.001);
        assertEquals("Описание", info.description());
        assertEquals(4.7, info.rating(), 0.001);
    }

    @Test
    void aggregateProductInfo_descriptionFails_usesDefaultDescription() {
        DataAggregator aggregator = new DataAggregator() {
            @Override
            protected double fetchPrice(String p) {
                return 899.99;
            }

            @Override
            protected String fetchDescription(String p) {
                throw new RuntimeException("desc down");
            }

            @Override
            protected double fetchRating(String p) {
                return 4.7;
            }
        };

        ProductInfo info = aggregator.aggregateProductInfo("Ноутбук");

        assertEquals(899.99, info.price(), 0.001);
        assertEquals("Нет данных", info.description());
        assertEquals(4.7, info.rating(), 0.001);
    }

    @Test
    void aggregateProductInfo_ratingFails_usesDefaultRating() {
        DataAggregator aggregator = new DataAggregator() {
            @Override
            protected double fetchPrice(String p) {
                return 899.99;
            }

            @Override
            protected String fetchDescription(String p) {
                return "Описание";
            }

            @Override
            protected double fetchRating(String p) {
                throw new RuntimeException("rating down");
            }
        };

        ProductInfo info = aggregator.aggregateProductInfo("Ноутбук");

        assertEquals(0.0, info.rating(), 0.001);
        assertEquals(899.99, info.price(), 0.001);
        assertEquals("Описание", info.description());
    }

    @Test
    void aggregateProductInfo_allServicesFail_usesAllDefaults() {
        DataAggregator aggregator = new DataAggregator() {
            @Override
            protected double fetchPrice(String p) {
                throw new RuntimeException("1");
            }

            @Override
            protected String fetchDescription(String p) {
                throw new RuntimeException("2");
            }

            @Override
            protected double fetchRating(String p) {
                throw new RuntimeException("3");
            }
        };

        ProductInfo info = aggregator.aggregateProductInfo("Ноутбук");

        assertEquals("Ноутбук", info.name());
        assertEquals(0.0, info.price(), 0.001);
        assertEquals("Нет данных", info.description());
        assertEquals(0.0, info.rating(), 0.001);
    }

    // параллельного выполнения тест
    @Test
    void aggregateProductInfo_runsInParallel() {
        DataAggregator aggregator = new DataAggregator() {
            @Override
            protected double fetchPrice(String p) {
                sleep(500);
                return 899.99;
            }

            @Override
            protected String fetchDescription(String p) {
                sleep(500);
                return "Описание";
            }

            @Override
            protected double fetchRating(String p) {
                sleep(500);
                return 4.7;
            }
        };

        long start = System.currentTimeMillis();
        ProductInfo info = aggregator.aggregateProductInfo("Ноутбук");
        long elapsed = System.currentTimeMillis() - start;

        assertNotNull(info);
        assertTrue(elapsed < 1200,
                "Ожидаемое время параллельного выполнение <1200ms. " +
                        "Заняло: "+elapsed+"ms");
    }

    // с имитацией задержек и ошибок тест
    @Test
    void aggregateProductInfo_realisticScenario_neverThrowsAndReturnsInfo() {
        DataAggregator aggregator = new DataAggregator(
                new java.util.Random(42), 50, 100, 0.2);

        for (int i = 0; i < 20; i++) {
            ProductInfo info = aggregator.aggregateProductInfo("Ноутбук");
            assertNotNull(info, "ProductInfo не должен быть null даже при сбоях");
            assertEquals("Ноутбук", info.name());
            assertNotNull(info.description());
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}