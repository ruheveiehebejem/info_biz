# Практическая работа №12 — вариант 16

Stream API, Comparator, Optional и функциональная обработка коллекций в Java.

## Структура

- `src/ru/edu/pr09/Sale.java` — неизменяемая запись продажи (исходный record).
- `SalesAnalyticsService.java` — 4 базовых метода Stream API и метод варианта `topSalesByRegion`.
- `SelfCheck.java` — 18 базовых проверок, 4 проверки варианта, data-driven и интерактивный режимы.
- `data/sample.csv` — исходные и дополнительные строки с ожидаемым результатом регионального top-2.
- `diagrams/` — исходники DOT и PNG диаграмм.
- `DECISIONS.md` и `REPORT.docx` — описание решений и отчёт.

## Сборка и запуск

Windows PowerShell:
```powershell
.\run_selfcheck.bat
java -cp out ru.edu.pr09.SelfCheck --interactive
```

Linux/macOS:
```bash
./run_selfcheck.sh
java -cp out ru.edu.pr09.SelfCheck --interactive
```

Компиляция выполняется стандартным `javac`, внешние библиотеки не требуются.

## Вариант 16

Часть А: зафиксировано базовое поведение `topSales` при пороге 50 000: сумма включается в выборку, если `amount >= min`, сортировка по убыванию суммы и ограничение `limit`.

Часть Б: `topSalesByRegion(List<Sale> sales, String region, int limit)` возвращает региональный top-N по убыванию суммы. Для отсутствующего региона возвращает пустой список.

## CSV

Формат: `id;manager;region;amount;expected`. Значение `expected`:
- `TOP2` — продажа должна входить в две крупнейшие продажи своего региона;
- `OUT` — продажа не должна входить в региональный top-2.

Пустые строки и комментарии `#` пропускаются.
