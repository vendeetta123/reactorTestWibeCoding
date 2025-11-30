package ru.rshbintech.itcorp.owndev.csp.testreactor;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

/**
 * Тест производительности для сравнения одного map с множественными операциями
 * против цепочки из нескольких map/flatMap операций
 */
@SpringBootTest
public class ReactorPerformanceTest {

    private static final int ITERATIONS = 1_000_000;
    private static final int WARMUP_ITERATIONS = 10_000;

    /**
     * Подход 1: Все операции в одном map
     * Выполняются: конкатенация строк, математические операции, преобразование типов
     */
    public Mono<String> singleMapApproach(Integer input) {
        return Mono.just(input)
                .map(val -> {
                    // Операция 1: Умножение
                    int step1 = val * 2;

                    // Операция 2: Сложение
                    int step2 = step1 + 100;

                    // Операция 3: Деление
                    double step3 = step2 / 3.0;

                    // Операция 4: Возведение в степень
                    double step4 = Math.pow(step3, 2);

                    // Операция 5: Конкатенация строк
                    String step5 = "Result: " + step4;

                    // Операция 6: Преобразование к верхнему регистру
                    String step6 = step5.toUpperCase();

                    // Операция 7: Добавление суффикса
                    String step7 = step6 + " - PROCESSED";

                    // Операция 8: Замена символов
                    return step7.replace(":", " =>");
                });
    }

    /**
     * Подход 2: Каждая операция в отдельном map
     * Те же операции, но разбиты на отдельные map вызовы
     */
    public Mono<String> multipleMapApproach(Integer input) {
        return Mono.just(input)
                // Операция 1: Умножение
                .map(val -> val * 2)
                // Операция 2: Сложение
                .map(val -> val + 100)
                // Операция 3: Деление
                .map(val -> val / 3.0)
                // Операция 4: Возведение в степень
                .map(val -> Math.pow(val, 2))
                // Операция 5: Конкатенация строк
                .map(val -> "Result: " + val)
                // Операция 6: Преобразование к верхнему регистру
                .map(String::toUpperCase)
                // Операция 7: Добавление суффикса
                .map(val -> val + " - PROCESSED")
                // Операция 8: Замена символов
                .map(val -> val.replace(":", " =>"));
    }

    /**
     * Подход 3: Flux с одним map для множественных элементов
     */
    public Flux<String> singleMapFluxApproach(Integer start, Integer end) {
        return Flux.range(start, end - start + 1)
                .map(val -> {
                    int step1 = val * 3;
                    int step2 = step1 - 50;
                    double step3 = step2 / 2.0;
                    double step4 = Math.sqrt(Math.abs(step3));
                    String step5 = "Value: " + step4;
                    String step6 = step5.toLowerCase();
                    String step7 = step6 + " | ID:" + val;
                    return step7.trim();
                });
    }

    /**
     * Подход 4: Flux с множественными map
     */
    public Flux<String> multipleMapFluxApproach(Integer start, Integer end) {
        return Flux.range(start, end - start + 1)
                .map(val -> val * 3)
                .map(val -> val - 50)
                .map(val -> val / 2.0)
                .map(val -> Math.sqrt(Math.abs(val)))
                .map(val -> "Value: " + val)
                .map(String::toLowerCase)
                .flatMap(val -> Flux.range(1, 1).map(i -> val + " | ID:" + i))
                .map(String::trim);
    }

    @Test
    public void testMonoSingleMapPerformance() {
        System.out.println("\n=== WARMUP: Mono Single Map ===");
        warmup(() -> singleMapApproach(42).block());

        System.out.println("\n=== TESTING: Mono Single Map ===");
        long duration = measurePerformance(() -> singleMapApproach(42).block(), ITERATIONS);

        System.out.printf("Mono Single Map: %d операций за %d мс (%.2f ops/ms)%n",
                ITERATIONS, duration, (double) ITERATIONS / duration);
    }

    @Test
    public void testMonoMultipleMapPerformance() {
        System.out.println("\n=== WARMUP: Mono Multiple Maps ===");
        warmup(() -> multipleMapApproach(42).block());

        System.out.println("\n=== TESTING: Mono Multiple Maps ===");
        long duration = measurePerformance(() -> multipleMapApproach(42).block(), ITERATIONS);

        System.out.printf("Mono Multiple Maps: %d операций за %d мс (%.2f ops/ms)%n",
                ITERATIONS, duration, (double) ITERATIONS / duration);
    }

    @Test
    public void testFluxSingleMapPerformance() {
        System.out.println("\n=== WARMUP: Flux Single Map ===");
        warmup(() -> singleMapFluxApproach(1, 100).collectList().block());

        System.out.println("\n=== TESTING: Flux Single Map ===");
        long duration = measurePerformance(() -> singleMapFluxApproach(1, 100).collectList().block(), 10000);

        System.out.printf("Flux Single Map: 10000 операций за %d мс (%.2f ops/ms)%n",
                duration, 10000.0 / duration);
    }

    @Test
    public void testFluxMultipleMapPerformance() {
        System.out.println("\n=== WARMUP: Flux Multiple Maps ===");
        warmup(() -> multipleMapFluxApproach(1, 100).collectList().block());

        System.out.println("\n=== TESTING: Flux Multiple Maps ===");
        long duration = measurePerformance(() -> multipleMapFluxApproach(1, 100).collectList().block(), 10000);

        System.out.printf("Flux Multiple Maps: 10000 операций за %d мс (%.2f ops/ms)%n",
                duration, 10000.0 / duration);
    }

    @Test
    public void compareAllApproaches() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("СРАВНИТЕЛЬНЫЙ ТЕСТ ПРОИЗВОДИТЕЛЬНОСТИ PROJECT REACTOR");
        System.out.println("=".repeat(60));

        // Разогрев
        System.out.println("\nРазогрев JVM...");
        warmup(() -> singleMapApproach(42).block());
        warmup(() -> multipleMapApproach(42).block());
        warmup(() -> singleMapFluxApproach(1, 100).collectList().block());
        warmup(() -> multipleMapFluxApproach(1, 100).collectList().block());

        // Mono тесты
        System.out.println("\n--- MONO ТЕСТЫ ---");
        long monoSingleDuration = measurePerformance(() -> singleMapApproach(42).block(), ITERATIONS);
        System.out.printf("✓ Single Map:    %d операций за %d мс (%.2f ops/ms)%n",
                ITERATIONS, monoSingleDuration, (double) ITERATIONS / monoSingleDuration);

        long monoMultipleDuration = measurePerformance(() -> multipleMapApproach(42).block(), ITERATIONS);
        System.out.printf("✓ Multiple Maps: %d операций за %d мс (%.2f ops/ms)%n",
                ITERATIONS, monoMultipleDuration, (double) ITERATIONS / monoMultipleDuration);

        double monoDiff = ((double) monoMultipleDuration / monoSingleDuration - 1) * 100;
        System.out.printf("→ Разница: %.2f%% %s%n", Math.abs(monoDiff),
                monoDiff > 0 ? "(Multiple медленнее)" : "(Single медленнее)");

        // Flux тесты
        System.out.println("\n--- FLUX ТЕСТЫ (100 элементов) ---");
        int fluxIterations = 10000;
        long fluxSingleDuration = measurePerformance(() -> singleMapFluxApproach(1, 100).collectList().block(), fluxIterations);
        System.out.printf("✓ Single Map:    %d операций за %d мс (%.2f ops/ms)%n",
                fluxIterations, fluxSingleDuration, (double) fluxIterations / fluxSingleDuration);

        long fluxMultipleDuration = measurePerformance(() -> multipleMapFluxApproach(1, 100).collectList().block(), fluxIterations);
        System.out.printf("✓ Multiple Maps: %d операций за %d мс (%.2f ops/ms)%n",
                fluxIterations, fluxMultipleDuration, (double) fluxIterations / fluxMultipleDuration);

        double fluxDiff = ((double) fluxMultipleDuration / fluxSingleDuration - 1) * 100;
        System.out.printf("→ Разница: %.2f%% %s%n", Math.abs(fluxDiff),
                fluxDiff > 0 ? "(Multiple медленнее)" : "(Single медленнее)");

        // Итоговые выводы
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ВЫВОДЫ:");
        System.out.println("- Mono Single Map:    " + formatTime(monoSingleDuration) + " на " + ITERATIONS + " операций");
        System.out.println("- Mono Multiple Maps: " + formatTime(monoMultipleDuration) + " на " + ITERATIONS + " операций");
        System.out.println("- Flux Single Map:    " + formatTime(fluxSingleDuration) + " на " + fluxIterations + " операций");
        System.out.println("- Flux Multiple Maps: " + formatTime(fluxMultipleDuration) + " на " + fluxIterations + " операций");
        System.out.println("=".repeat(60));
    }

    private void warmup(Runnable task) {
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            task.run();
        }
    }

    private long measurePerformance(Runnable task, int iterations) {
        Instant start = Instant.now();
        for (int i = 0; i < iterations; i++) {
            task.run();
        }
        Instant end = Instant.now();
        return Duration.between(start, end).toMillis();
    }

    private String formatTime(long millis) {
        if (millis < 1000) {
            return millis + " мс";
        } else {
            return String.format("%.2f сек", millis / 1000.0);
        }
    }

    /**
     * Демонстрационный тест корректности результатов
     */
    @Test
    public void verifyResultsAreIdentical() {
        String result1 = singleMapApproach(42).block();
        String result2 = multipleMapApproach(42).block();

        System.out.println("\n--- ПРОВЕРКА КОРРЕКТНОСТИ ---");
        System.out.println("Single Map Result:   " + result1);
        System.out.println("Multiple Map Result: " + result2);

        assert result1 != null && result1.equals(result2) : "Результаты должны быть одинаковыми!";
        System.out.println("Результаты идентичны: " + result1.equals(result2));
    }
}

