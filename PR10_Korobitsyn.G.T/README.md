# Практическая работа №10 — вариант 16

Интерфейсы, полиморфизм и замена условной логики в Java.

## Сборка и запуск (Windows PowerShell)

```powershell
.\run_selfcheck.bat
java -cp out ru.edu.pr07.SelfCheck --interactive
```

## Интерактивный режим

Вводите одну строку: `TYPE distanceKm weightKg orderAmount`.

Примеры:
```text
STANDARD 12 4.5 12000
EXPRESS 5 1.2 4000
PICKUP 0 10 8000
POSTAL 20 1.5 5000
exit
```

## Вариант 16

- Часть А: добавлен тип `POSTAL` и `PostalPolicy`: вес не более 2 кг, стоимость `max(300, distanceKm * 20)`.
- Часть Б: добавлен `DeliveryService.addPostalCost(DeliveryService, DeliveryRequest)`, который создаёт запрос POSTAL и вызывает общий `service.calculate`.

Исходные политики STANDARD, EXPRESS и PICKUP сохранены по условиям задания. `DeliveryService.calculate` использует Factory и полиморфный вызов, без if-else по типам.
