# Reactor Performance Test

## Описание
Проект для тестирования производительности различных подходов к использованию операторов `map` и `flatMap` в Project Reactor.

## Цель тестирования
Сравнить влияние количества операторов `map`/`flatMap` в реактивной цепочке на производительность:
- **Подход 1**: Все операции в одном `map` (5-10 действий в одном блоке)
- **Подход 2**: Каждая операция в отдельном `map`/`flatMap`

## Структура тестов

### 1. ReactorPerformanceTest.java
Простой JUnit тест с ручным измерением времени выполнения.

**Методы:**
- `singleMapApproach()` - все операции в одном map
- `multipleMapApproach()` - каждая операция в отдельном map
- `singleMapFluxApproach()` - Flux с одним map
- `multipleMapFluxApproach()` - Flux с множественными map

**Запуск:**
```bash
mvn test -Dtest=ReactorPerformanceTest#compareAllApproaches
```

Или запустить отдельные тесты:
```bash
mvn test -Dtest=ReactorPerformanceTest#testMonoSingleMapPerformance
mvn test -Dtest=ReactorPerformanceTest#testMonoMultipleMapPerformance
mvn test -Dtest=ReactorPerformanceTest#testFluxSingleMapPerformance
mvn test -Dtest=ReactorPerformanceTest#testFluxMultipleMapPerformance
mvn test -Dtest=ReactorPerformanceTest#verifyResultsAreIdentical
```

### 2. ReactorJMHBenchmark.java
JMH (Java Microbenchmark Harness) бенчмарк для более точных измерений.

**Бенчмарки:**
- `benchmarkMonoSingleMap()` - Mono с одним map
- `benchmarkMonoMultipleMaps()` - Mono с множественными map
- `benchmarkFluxSingleMap()` - Flux с одним map
- `benchmarkFluxMultipleMaps()` - Flux с множественными map
- `benchmarkSingleFlatMap()` - один flatMap
- `benchmarkMultipleFlatMaps()` - множественные flatMap
- `benchmarkSingleMapWithFlatMap()` - комбинация в одном блоке
- `benchmarkMultipleMapWithFlatMap()` - комбинация разделенная

**Запуск через main метод:**
Просто запустите `ReactorJMHBenchmark.main()` в IDE

**Запуск через Maven:**
```bash
mvn clean install
java -cp target/testReactor-0.0.1-SNAPSHOT.jar ru.rshbintech.itcorp.owndev.csp.testreactor.ReactorJMHBenchmark
```

## Операции в тестах

### Mono тесты (8 операций):
1. Умножение на 2
2. Сложение с 100
3. Деление на 3
4. Возведение в степень
5. Конкатенация со строкой
6. Преобразование к верхнему регистру
7. Добавление суффикса
8. Замена символов

### Flux тесты (8 операций):
1. Умножение на 3
2. Вычитание 50
3. Деление на 2
4. Извлечение квадратного корня
5. Конкатенация со строкой
6. Преобразование к нижнему регистру
7. Добавление ID через flatMap
8. Обрезка пробелов

## Зависимости

Проект использует:
- Spring Boot 4.0.0
- Spring WebFlux (включает Reactor)
- Project Reactor Core
- Project Reactor Test
- JMH 1.37 (для микробенчмарков)

## Ожидаемые результаты

Тесты покажут:
1. Время выполнения обоих подходов
2. Количество операций в миллисекунду
3. Процентную разницу в производительности
4. Подтверждение корректности (одинаковые результаты)

## Примечания

- Warmup iterations используется для "разогрева" JVM перед замерами
- JMH предоставляет более точные результаты с учетом оптимизаций JIT
- Рекомендуется запускать тесты несколько раз для получения стабильных результатов
- Для production кода выбор подхода зависит не только от производительности, но и от читаемости и поддерживаемости

## Быстрый старт

1. Установите зависимости:
```bash
mvn clean install
```

2. Запустите быстрый тест:
```bash
mvn test -Dtest=ReactorPerformanceTest#compareAllApproaches
```

3. Посмотрите на результаты в консоли - они покажут разницу в производительности между подходами.

