# TSN_JDBC_MYSQL

Простой учебный пример подключения к MySQL и чтения любой таблицы через JDBC (**Apache Maven**, **JDK 17 / 21 / 25 LTS**, **UTF-8**, **JUnit 5**).

> Прежняя версия проекта (NetBeans Ant + JDK 11) сохранена в теге [`v1-ant`](../../tree/v1-ant).

## Скриншоты

![Вывод программы TSN_JDBC_MYSQL](screenshot1.png)

![Прохождение модульных тестов JUnit 5 на H2](screenshot2.png)

## Структура проекта

- `src/main/java/tsn/jdbc/mysql/Launch.java` – единственный основной класс: читает параметры из `db.properties` (или `DB_URL`, `DB_USER`, `DB_PASSWORD`), выполняет `SELECT` и универсально выводит любую таблицу через `ResultSetMetaData`.
- `src/main/resources/db.properties` – настройки подключения (часовой пояс UTC+5, UTF-8).
- `src/main/resources/schema.sql` – SQL-скрипт создания базы `tsn_demo` и таблицы `my_books`.
- `src/test/java/tsn/jdbc/mysql/LaunchTest.java` – модульный тест JUnit 5 (работает автономно на H2 без запуска MySQL).

## Подготовка и запуск

1. Выполните скрипт `src/main/resources/schema.sql` в MySQL.
2. Укажите пароль БД в `src/main/resources/db.properties` или в переменной окружения `DB_PASSWORD`.
3. В **Apache NetBeans** откройте проект через `pom.xml` и нажмите **Run (F6)**, либо используйте команды:

```bash
mvn clean test
mvn exec:java
mvn package
java -jar target/tsn-jdbc-mysql-2.0.0.jar
```
