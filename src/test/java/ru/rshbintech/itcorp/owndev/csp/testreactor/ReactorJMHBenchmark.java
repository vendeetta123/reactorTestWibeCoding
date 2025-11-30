package ru.rshbintech.itcorp.owndev.csp.testreactor;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeUnit;

/**
 * JMH Benchmark для более точного измерения производительности
 * Запуск: mvn clean install && java -jar target/benchmarks.jar
 * или просто запустите main метод
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Fork(value = 1, warmups = 1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class ReactorJMHBenchmark {

    private static final Integer INPUT_VALUE = 42;
    private static final Integer FLUX_START = 1;
    private static final Integer FLUX_END = 100;

    /**
     * Benchmark: Mono с одним map
     */
    @Benchmark
    public String benchmarkMonoSingleMap() {
        return Mono.just(INPUT_VALUE)
                .map(val -> {
                    int step1 = val * 2;
                    int step2 = step1 + 100;
                    double step3 = step2 / 3.0;
                    double step4 = Math.pow(step3, 2);
                    String step5 = "Result: " + step4;
                    String step6 = step5.toUpperCase();
                    String step7 = step6 + " - PROCESSED";
                    return step7.replace(":", " =>");
                })
                .block();
    }

    /**
     * Benchmark: Mono с множественными map
     */
    @Benchmark
    public String benchmarkMonoMultipleMaps() {
        return Mono.just(INPUT_VALUE)
                .map(val -> val * 2)
                .map(val -> val + 100)
                .map(val -> val / 3.0)
                .map(val -> Math.pow(val, 2))
                .map(val -> "Result: " + val)
                .map(String::toUpperCase)
                .map(val -> val + " - PROCESSED")
                .map(val -> val.replace(":", " =>"))
                .block();
    }

    /**
     * Benchmark: Flux с одним map (более сложный пример)
     */
    @Benchmark
    public Integer benchmarkFluxSingleMap() {
        return Flux.range(FLUX_START, FLUX_END - FLUX_START + 1)
                .map(val -> {
                    int step1 = val * 3;
                    int step2 = step1 - 50;
                    double step3 = step2 / 2.0;
                    double step4 = Math.sqrt(Math.abs(step3));
                    int step5 = (int) (step4 * 10);
                    int step6 = step5 % 100;
                    return step6 + val;
                })
                .reduce(0, Integer::sum)
                .block();
    }

    /**
     * Benchmark: Flux с множественными map
     */
    @Benchmark
    public Integer benchmarkFluxMultipleMaps() {
        return Flux.range(FLUX_START, FLUX_END - FLUX_START + 1)
                .map(val -> val * 3)
                .map(val -> val - 50)
                .map(val -> val / 2.0)
                .map(val -> Math.sqrt(Math.abs(val)))
                .map(val -> (int) (val * 10))
                .map(val -> val % 100)
                .flatMap(val -> Flux.range(1, 1).map(i -> val + i))
                .reduce(0, Integer::sum)
                .block();
    }

    /**
     * Benchmark: Комбинация flatMap (один против множественных)
     */
    @Benchmark
    public String benchmarkSingleFlatMap() {
        return Mono.just(INPUT_VALUE)
                .flatMap(val -> {
                    int result1 = val * 2;
                    int result2 = result1 + 50;
                    String result3 = "Value: " + result2;
                    return Mono.just(result3.toUpperCase());
                })
                .block();
    }

    @Benchmark
    public String benchmarkMultipleFlatMaps() {
        return Mono.just(INPUT_VALUE)
                .flatMap(val -> Mono.just(val * 2))
                .flatMap(val -> Mono.just(val + 50))
                .flatMap(val -> Mono.just("Value: " + val))
                .flatMap(val -> Mono.just(val.toUpperCase()))
                .block();
    }

    /**
     * Benchmark: Цепочка с чередованием map и flatMap (один большой блок)
     */
    @Benchmark
    public String benchmarkSingleMapWithFlatMap() {
        return Mono.just(INPUT_VALUE)
                .flatMap(val -> {
                    int step1 = val * 2;
                    int step2 = step1 + 100;
                    double step3 = step2 / 3.0;
                    String result = "Computed: " + step3;
                    return Mono.just(result)
                            .map(s -> s.toUpperCase() + " [DONE]");
                })
                .block();
    }

    /**
     * Benchmark: Цепочка с чередованием map и flatMap (разделенные)
     */
    @Benchmark
    public String benchmarkMultipleMapWithFlatMap() {
        return Mono.just(INPUT_VALUE)
                .map(val -> val * 2)
                .map(val -> val + 100)
                .map(val -> val / 3.0)
                .flatMap(val -> Mono.just("Computed: " + val))
                .map(String::toUpperCase)
                .flatMap(val -> Mono.just(val + " [DONE]"))
                .block();
    }

    /**
     * Main метод для запуска бенчмарков
     */
    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(ReactorJMHBenchmark.class.getSimpleName())
                .forks(1)
                .warmupIterations(3)
                .measurementIterations(5)
                .build();

        new Runner(opt).run();
    }
}

