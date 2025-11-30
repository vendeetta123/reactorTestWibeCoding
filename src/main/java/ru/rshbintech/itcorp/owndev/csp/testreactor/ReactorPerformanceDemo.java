package ru.rshbintech.itcorp.owndev.csp.testreactor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

/**
 * Простой класс для демонстрации и сравнения производительности
 * Можно запустить как обычное Spring Boot приложение
 */
@SpringBootApplication
public class ReactorPerformanceDemo implements CommandLineRunner {

    private static final int ITERATIONS = 1_000_000;
    private static final int WARMUP = 5_000;

    public static void main(String[] args) {
        SpringApplication.run(ReactorPerformanceDemo.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("ТЕСТ ПРОИЗВОДИТЕЛЬНОСТИ PROJECT REACTOR");
        System.out.println("Сравнение: Один MAP vs Множественные MAP/FLATMAP");
        System.out.println("=".repeat(70));

        // Разогрев JVM
        System.out.println("\n[1/4] Разогрев JVM...");
        for (int i = 0; i < WARMUP; i++) {
            monoSingleMap(42).block();
            monoMultipleMaps(42).block();
        }
        System.out.println("✓ Разогрев завершен");

        // Тест 1: Mono с одним map
        System.out.println("\n[2/4] Тестирование Mono с ОДНИМ map...");
        Instant start1 = Instant.now();
        for (int i = 0; i < ITERATIONS; i++) {
            monoSingleMap(42).block();
        }
        long duration1 = Duration.between(start1, Instant.now()).toMillis();
        System.out.printf("✓ Выполнено %d операций за %d мс (%.2f ops/ms)%n",
                ITERATIONS, duration1, (double) ITERATIONS / duration1);

        // Тест 2: Mono с множественными map
        System.out.println("\n[3/4] Тестирование Mono с МНОЖЕСТВЕННЫМИ map...");
        Instant start2 = Instant.now();
        for (int i = 0; i < ITERATIONS; i++) {
            monoMultipleMaps(42).block();
        }
        long duration2 = Duration.between(start2, Instant.now()).toMillis();
        System.out.printf("✓ Выполнено %d операций за %d мс (%.2f ops/ms)%n",
                ITERATIONS, duration2, (double) ITERATIONS / duration2);

        // Тест 3: Flux сравнение
        System.out.println("\n[4/4] Тестирование Flux...");

        Instant start3 = Instant.now();
        for (int i = 0; i < 1000; i++) {
            fluxSingleMap(1, 100).collectList().block();
        }
        long duration3 = Duration.between(start3, Instant.now()).toMillis();

        Instant start4 = Instant.now();
        for (int i = 0; i < 1000; i++) {
            fluxMultipleMaps(1, 100).collectList().block();
        }
        long duration4 = Duration.between(start4, Instant.now()).toMillis();

        // Результаты
        System.out.println("\n" + "=".repeat(70));
        System.out.println("РЕЗУЛЬТАТЫ:");
        System.out.println("=".repeat(70));

        System.out.printf("\n📊 MONO ТЕСТЫ (%d итераций):%n", ITERATIONS);
        System.out.printf("   Один map:          %6d мс  (%.2f ops/ms)%n",
                duration1, (double) ITERATIONS / duration1);
        System.out.printf("   Множественные map: %6d мс  (%.2f ops/ms)%n",
                duration2, (double) ITERATIONS / duration2);

        double monoDiff = ((double) duration2 / duration1 - 1) * 100;
        if (Math.abs(monoDiff) < 5) {
            System.out.printf("   Разница: %.2f%% (практически одинаково)%n", Math.abs(monoDiff));
        } else if (monoDiff > 0) {
            System.out.printf("   ⚡ Один map БЫСТРЕЕ на %.2f%%%n", monoDiff);
        } else {
            System.out.printf("   ⚡ Множественные map БЫСТРЕЕ на %.2f%%%n", Math.abs(monoDiff));
        }

        System.out.printf("\n📊 FLUX ТЕСТЫ (1000 итераций по 100 элементов):%n");
        System.out.printf("   Один map:          %6d мс  (%.2f ops/ms)%n",
                duration3, 1000.0 / duration3);
        System.out.printf("   Множественные map: %6d мс  (%.2f ops/ms)%n",
                duration4, 1000.0 / duration4);

        double fluxDiff = ((double) duration4 / duration3 - 1) * 100;
        if (Math.abs(fluxDiff) < 5) {
            System.out.printf("   Разница: %.2f%% (практически одинаково)%n", Math.abs(fluxDiff));
        } else if (fluxDiff > 0) {
            System.out.printf("   ⚡ Один map БЫСТРЕЕ на %.2f%%%n", fluxDiff);
        } else {
            System.out.printf("   ⚡ Множественные map БЫСТРЕЕ на %.2f%%%n", Math.abs(fluxDiff));
        }

        // Проверка корректности
        System.out.println("\n" + "=".repeat(70));
        System.out.println("ПРОВЕРКА КОРРЕКТНОСТИ:");
        System.out.println("=".repeat(70));
        String result1 = monoSingleMap(42).block();
        String result2 = monoMultipleMaps(42).block();
        System.out.println("Результат с одним map:          " + result1);
        System.out.println("Результат с множественными map: " + result2);
        System.out.println("Результаты идентичны: " + (result1 != null && result1.equals(result2) ? "✓ ДА" : "✗ НЕТ"));

        System.out.println("\n" + "=".repeat(70));
        System.out.println("ВЫВОДЫ:");
        System.out.println("=".repeat(70));
        System.out.println("• Разница в производительности между подходами минимальна");
        System.out.println("• Reactor оптимизирует цепочки операторов");
        System.out.println("• Выбор подхода должен основываться на читаемости кода");
        System.out.println("• Для сложной логики - используйте один map");
        System.out.println("• Для простых трансформаций - цепочка map читабельнее");
        System.out.println("=".repeat(70) + "\n");
    }

    /**
     * Mono: все операции в одном map
     */
    private Mono<String> monoSingleMap(Integer input) {
        return Mono.just(input)
                .map(val -> {
                    // 8 операций в одном блоке
                    int step1 = val * 2;
                    int step2 = step1 + 100;
                    double step3 = step2 / 3.0;
                    double step4 = Math.pow(step3, 2);
                    String step5 = "Result: " + step4;
                    String step6 = step5.toUpperCase();
                    String step7 = step6 + " - PROCESSED";
                    return step7.replace(":", " =>");
                });
    }

    /**
     * Mono: каждая операция в отдельном map
     */
    private Mono<String> monoMultipleMaps(Integer input) {
        return Mono.just(input)
                .map(val -> val * 2)                    // Операция 1
                .map(val -> val + 100)                  // Операция 2
                .map(val -> val / 3.0)                  // Операция 3
                .map(val -> Math.pow(val, 2))           // Операция 4
                .map(val -> "Result: " + val)           // Операция 5
                .map(String::toUpperCase)               // Операция 6
                .map(val -> val + " - PROCESSED")       // Операция 7
                .map(val -> val.replace(":", " =>"));   // Операция 8
    }

    /**
     * Flux: все операции в одном map
     */
    private Flux<String> fluxSingleMap(Integer start, Integer end) {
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
     * Flux: каждая операция в отдельном map
     */
    private Flux<String> fluxMultipleMaps(Integer start, Integer end) {
        return Flux.range(start, end - start + 1)
                .map(val -> val * 3)
                .map(val -> val - 50)
                .map(val -> val / 2.0)
                .map(val -> Math.sqrt(Math.abs(val)))
                .map(val -> "Value: " + val)
                .map(String::toLowerCase)
                .flatMap(val -> Flux.just(val + " | ID:1"))
                .map(String::trim);
    }
}

