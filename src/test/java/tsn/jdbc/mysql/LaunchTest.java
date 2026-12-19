package tsn.jdbc.mysql;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

/**
 * Модульный тест JUnit 5: проверяет чтение таблицы через JDBC на встроенной БД H2 (без запуска MySQL).
 */
class LaunchTest {

    @Test
    void readsAnyTableUsingResultSetMetaData() throws SQLException {
        // Создаём временную базу данных H2 в оперативной памяти (режим совместимости с MySQL)
        String url = "jdbc:h2:mem:tsn_jdbc_simple;MODE=MySQL;DB_CLOSE_DELAY=-1";
        try (Connection conn = DriverManager.getConnection(url, "sa", "");
             Statement st = conn.createStatement()) {
            st.execute("DROP TABLE IF EXISTS my_books");
            st.execute("CREATE TABLE my_books (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100), author VARCHAR(100))");
            st.execute("INSERT INTO my_books (name, author) VALUES ('Effective Java', 'Joshua Bloch')");
            st.execute("INSERT INTO my_books (name, author) VALUES ('Современное программирование', 'Талипов С.Н.')");
        }

        // Вызываем тестируемый метод чтения таблицы
        String text = Launch.readTableAsText(url, "sa", "", "SELECT * FROM my_books");

        // Проверяем, что в результате есть и латиница, и кириллица
        assertTrue(text.contains("Effective Java"));
        assertTrue(text.contains("Талипов С.Н."));
    }
}
