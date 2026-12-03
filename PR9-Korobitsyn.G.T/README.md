# Практическая работа №9. Коллекции Java и складской учёт

Исходный `starter_project` доработан по заданию практической работы №9. Индивидуальный вариант: 16.

## Сборка и запуск

Из каталога `starter_project`:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr06.SelfCheck
```

Интерактивный режим, предусмотренный заданием:

```bash
java -cp out ru.edu.pr06.SelfCheck --interactive
```

## Вариант 16

- Часть А: `receive` с количеством больше 500 записывает неподтверждённое движение (`confirmed == false`); остаток не увеличивается. При количестве до 500 включительно движение подтверждено и остаток увеличивается.
- Часть Б: `addUnconfirmedMovements(Warehouse wh)` возвращает новый список движений с `quantity > 500` и `confirmed == false`.

Исходные файлы запуска `run_selfcheck.bat` и `run_selfcheck.sh` сохранены из архива преподавателя.
