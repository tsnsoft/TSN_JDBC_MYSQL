package tsn.jdbc.mysql;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Простейший учебный пример подключения к СУБД MySQL и вывода любой таблицы через JDBC.
 */
public class Launch {

    public static void main(String[] args) {
        // Принудительно включаем UTF-8 для консоли (важно для кириллицы в NetBeans на JDK 17)
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        // Загружаем параметры подключения (URL, логин и пароль) из db.properties или переменных окружения
        Properties cfg = loadConfig();
        String url = cfg.getProperty("db.url");
        String user = cfg.getProperty("db.user");
        String password = cfg.getProperty("db.password");

        System.out.println("Подключение к БД: " + url);
        System.out.println("Пользователь:     " + user);
        System.out.println();

        try {
            // Выполняем SQL-запрос и выводим результат в консоль (подходит для любой таблицы БД)
            String output = readTableAsText(url, user, password, "SELECT * FROM my_books");
            System.out.print(output);
        } catch (SQLException e) {
            // Выводим понятное сообщение, если сервер MySQL недоступен или неверный пароль
            System.err.println("Ошибка доступа к базе данных: " + e.getMessage());
            System.err.println("Проверьте, запущен ли MySQL, выполнен ли schema.sql и указан ли пароль в db.properties (или DB_PASSWORD).");
        } finally {
            // Корректно останавливаем фоновый поток очистки соединений драйвера MySQL
            AbandonedConnectionCleanupThread.checkedShutdown();
        }
    }

    /**
     * Подключается к базе данных, выполняет SELECT-запрос и формирует текстовую таблицу
     * для произвольного набора столбцов (используется ResultSetMetaData).
     */
    public static String readTableAsText(String url, String user, String password, String sql) throws SQLException {
        StringBuilder sb = new StringBuilder();

        // Конструкция try-with-resources автоматически закроет ResultSet, PreparedStatement и Connection
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet table = statement.executeQuery()) {

            // Получаем метаданные результата: количество столбцов и их названия
            ResultSetMetaData meta = table.getMetaData();
            int cols = meta.getColumnCount();

            // Формируем строку заголовков столбцов
            for (int j = 1; j <= cols; j++) {
                sb.append(meta.getColumnLabel(j)).append("\t\t");
            }
            sb.append(System.lineSeparator());

            // Последовательно перебираем все строки результата
            while (table.next()) {
                for (int j = 1; j <= cols; j++) {
                    sb.append(table.getString(j)).append("\t\t");
                }
                sb.append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    /**
     * Загружает настройки из файла src/main/resources/db.properties.
     * Если заданы системные свойства (-Ddb.*) или переменные окружения (DB_*), они имеют приоритет.
     */
    public static Properties loadConfig() {
        Properties props = new Properties();
        try (InputStream in = Launch.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                // Читаем файл настроек строго в кодировке UTF-8
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать /db.properties", e);
        }
        // Переопределяем параметры, если они переданы через -D или переменные окружения
        override(props, "db.url", "DB_URL");
        override(props, "db.user", "DB_USER");
        override(props, "db.password", "DB_PASSWORD");
        return props;
    }

    /**
     * Подставляет значение из системного свойства или переменной окружения, если оно задано.
     */
    private static void override(Properties props, String key, String envName) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(envName);
        }
        if (value != null && !value.isBlank()) {
            props.setProperty(key, value.trim());
        }
    }
}
