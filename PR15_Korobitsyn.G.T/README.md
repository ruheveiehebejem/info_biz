# Практическая работа №15 — вариант 16

**Тема:** базовые паттерны проектирования на прикладной задаче.

## Что реализовано
- `NotificationChannel` задаёт общий контракт `supports()` и `send()`.
- `EmailChannel`, `SmsChannel`, `InternalChannel` и новый `MatrixChannel` реализуют общий интерфейс.
- `ChannelFactory` выбирает реализацию по `ChannelType`.
- `NotificationService` получает фабрику через конструктор и работает через `NotificationChannel`.
- Общие данные запроса (`type`, `recipient`, `message`) проверяются до выбора канала.
- Вариант 16А: добавлен канал MATRIX; room ID должен начинаться с `!` или `#`.
- Вариант 16Б: `SelfCheck.addMatrixCount(NotificationResult)` считает успешный результат MATRIX; `countMatrixResults` агрегирует подготовленный список.
- `SelfCheck` выполняет 18 базовых и 4 проверки варианта.
- `data/sample.csv` содержит корректные и некорректные запросы всех каналов.

## Запуск (JDK 17+)
Linux/macOS:
```bash
./run_selfcheck.sh
```
Windows:
```bat
run_selfcheck.bat
```
Можно передать собственный CSV:
```bash
java -cp out ru.edu.pr12.SelfCheck data/sample.csv
```

Проект использует только стандартную библиотеку Java SE. Maven и сторонние библиотеки не требуются.
