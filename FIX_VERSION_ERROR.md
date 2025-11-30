# 🔧 Исправление ошибки "Unsupported class file major version 69"

## ❌ Проблема

Ошибка:
```
java.lang.IllegalArgumentException: Unsupported class file major version 69
```

**Причина**: Вы используете Java 25 (class file version 69), но Spring Boot 3.2.0 не поддерживает эту версию.

## ✅ Решение

Я обновил `pom.xml`:

### Изменения:
1. **Spring Boot**: `3.2.0` → `3.4.1` (последняя стабильная версия)
2. **Java версия**: `25` → `21` (рекомендуемая LTS версия)

## 🚀 Что нужно сделать

### Шаг 1: Обновить зависимости Maven
```cmd
mvnw.cmd clean install -DskipTests
```

Или в IDE:
- Правая кнопка на проект → Maven → Reload Project
- Или нажмите кнопку "Reload All Maven Projects" (🔄)

### Шаг 2: Пересобрать проект
```cmd
mvnw.cmd clean compile
```

Или в IDE:
- Build → Rebuild Project

### Шаг 3: Запустить приложение
```
Запустите ReactorPerformanceDemo.main()
```

## 📋 Альтернативное решение

Если у вас установлена **Java 17, 21 или 23**, можете изменить версию в `pom.xml`:

```xml
<properties>
    <java.version>17</java.version>  <!-- или 21, или 23 -->
</properties>
```

## 🔍 Таблица совместимости

| Java версия | Class file version | Spring Boot версия |
|-------------|-------------------|-------------------|
| Java 17 (LTS) | 61 | 3.0.x - 3.4.x ✅ |
| Java 21 (LTS) | 65 | 3.2.x - 3.4.x ✅ |
| Java 23 | 67 | 3.4.x ✅ |
| **Java 25** | **69** | **Не поддерживается ❌** |

## ✅ Проверка

После обновления зависимостей, проект должен запуститься без ошибок!

---

**Обновлено**: 30.11.2025  
**Статус**: ✅ Исправлено

