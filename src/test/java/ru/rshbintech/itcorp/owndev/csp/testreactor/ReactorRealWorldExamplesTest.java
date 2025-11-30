package ru.rshbintech.itcorp.owndev.csp.testreactor;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

/**
 * Дополнительные примеры тестирования производительности
 * с использованием реальных сценариев
 */
public class ReactorRealWorldExamplesTest {

    /**
     * Сценарий 1: Обработка данных пользователя
     * Одна большая map с валидацией и трансформацией
     */
    @Test
    public void testUserDataProcessing_SingleMap() {
        Mono<UserDto> result = Mono.just(new UserData("john.doe@example.com", "John", "Doe", 25))
                .map(user -> {
                    // Все операции в одном map
                    String email = user.email.toLowerCase().trim();
                    String fullName = user.firstName + " " + user.lastName;
                    boolean isAdult = user.age >= 18;
                    String category = user.age < 18 ? "junior" : user.age < 65 ? "adult" : "senior";
                    int yearOfBirth = 2024 - user.age;

                    return new UserDto(email, fullName, isAdult, category, yearOfBirth);
                });

        StepVerifier.create(result)
                .expectNextMatches(dto ->
                    dto.email.equals("john.doe@example.com") &&
                    dto.fullName.equals("John Doe") &&
                    dto.isAdult &&
                    dto.category.equals("adult") &&
                    dto.yearOfBirth == 1999
                )
                .verifyComplete();
    }

    /**
     * Сценарий 1: Обработка данных пользователя
     * Множественные map для каждого преобразования
     */
    @Test
    public void testUserDataProcessing_MultipleMaps() {
        Mono<UserDto> result = Mono.just(new UserData("john.doe@example.com", "John", "Doe", 25))
                .map(user -> new UserDto(
                    user.email.toLowerCase().trim(),
                    null, false, null, 0))
                .map(dto -> new UserDto(
                    dto.email,
                    "John Doe",
                    false, null, 0))
                .map(dto -> new UserDto(
                    dto.email,
                    dto.fullName,
                    true,
                    null, 0))
                .map(dto -> new UserDto(
                    dto.email,
                    dto.fullName,
                    dto.isAdult,
                    "adult", 0))
                .map(dto -> new UserDto(
                    dto.email,
                    dto.fullName,
                    dto.isAdult,
                    dto.category,
                    1999));

        StepVerifier.create(result)
                .expectNextMatches(dto ->
                    dto.email.equals("john.doe@example.com") &&
                    dto.fullName.equals("John Doe") &&
                    dto.isAdult
                )
                .verifyComplete();
    }

    /**
     * Сценарий 2: Обработка потока заказов
     * Расчет цены с налогами и скидками
     */
    @Test
    public void testOrderProcessing_SingleMap() {
        Flux<OrderResult> result = Flux.just(
                new Order("ORDER1", 100.0, "VIP"),
                new Order("ORDER2", 50.0, "REGULAR"),
                new Order("ORDER3", 200.0, "VIP")
        )
        .map(order -> {
            // Сложный расчет в одном map
            double discount = order.customerType.equals("VIP") ? 0.15 : 0.05;
            double priceAfterDiscount = order.price * (1 - discount);
            double tax = priceAfterDiscount * 0.20;
            double finalPrice = priceAfterDiscount + tax;
            String status = finalPrice > 100 ? "PREMIUM" : "STANDARD";

            return new OrderResult(order.id, finalPrice, status);
        });

        StepVerifier.create(result)
                .expectNextCount(3)
                .verifyComplete();
    }

    /**
     * Сценарий 2: Обработка потока заказов
     * Цепочка преобразований
     */
    @Test
    public void testOrderProcessing_MultipleMaps() {
        Flux<OrderResult> result = Flux.just(
                new Order("ORDER1", 100.0, "VIP"),
                new Order("ORDER2", 50.0, "REGULAR"),
                new Order("ORDER3", 200.0, "VIP")
        )
        .map(order -> new OrderCalc(order.id, order.price,
            order.customerType.equals("VIP") ? 0.15 : 0.05))
        .map(calc -> new OrderCalc(calc.id,
            calc.price * (1 - calc.discount), calc.discount))
        .map(calc -> new OrderCalc(calc.id, calc.price,
            calc.price * 0.20))
        .map(calc -> new OrderResult(calc.id, calc.price + calc.discount,
            calc.price > 100 ? "PREMIUM" : "STANDARD"));

        StepVerifier.create(result)
                .expectNextCount(3)
                .verifyComplete();
    }

    /**
     * Сценарий 3: Асинхронная обработка с задержками
     * Проверяет влияние на производительность при реальных задержках
     */
    @Test
    public void testAsyncProcessing_SingleMap() {
        long start = System.currentTimeMillis();

        Mono<String> result = Mono.just("data")
                .delayElement(Duration.ofMillis(10))
                .map(data -> {
                    String step1 = data.toUpperCase();
                    String step2 = step1 + "_PROCESSED";
                    String step3 = step2.replace("_", "-");
                    return step3;
                });

        String output = result.block();
        long duration = System.currentTimeMillis() - start;

        System.out.println("Async Single Map: " + duration + "ms, result: " + output);
        assert duration >= 10;
    }

    @Test
    public void testAsyncProcessing_MultipleMaps() {
        long start = System.currentTimeMillis();

        Mono<String> result = Mono.just("data")
                .delayElement(Duration.ofMillis(10))
                .map(String::toUpperCase)
                .map(data -> data + "_PROCESSED")
                .map(data -> data.replace("_", "-"));

        String output = result.block();
        long duration = System.currentTimeMillis() - start;

        System.out.println("Async Multiple Maps: " + duration + "ms, result: " + output);
        assert duration >= 10;
    }

    /**
     * Сценарий 4: Обработка с ошибками
     * Сравнение обработки ошибок в разных подходах
     */
    @Test
    public void testErrorHandling_SingleMap() {
        Mono<String> result = Mono.just(10)
                .map(val -> {
                    if (val < 0) throw new IllegalArgumentException("Negative value");
                    int doubled = val * 2;
                    int added = doubled + 100;
                    return "Result: " + added;
                })
                .onErrorReturn("Error occurred");

        StepVerifier.create(result)
                .expectNext("Result: 120")
                .verifyComplete();
    }

    @Test
    public void testErrorHandling_MultipleMaps() {
        Mono<String> result = Mono.just(10)
                .map(val -> {
                    if (val < 0) throw new IllegalArgumentException("Negative value");
                    return val;
                })
                .map(val -> val * 2)
                .map(val -> val + 100)
                .map(val -> "Result: " + val)
                .onErrorReturn("Error occurred");

        StepVerifier.create(result)
                .expectNext("Result: 120")
                .verifyComplete();
    }

    // Вспомогательные классы
    private record UserData(String email, String firstName, String lastName, int age) {}
    private record UserDto(String email, String fullName, boolean isAdult, String category, int yearOfBirth) {}
    private record Order(String id, double price, String customerType) {}
    private record OrderResult(String id, double finalPrice, String status) {}
    private record OrderCalc(String id, double price, double discount) {}
}

