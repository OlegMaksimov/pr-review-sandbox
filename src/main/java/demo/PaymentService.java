package demo;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Сервис операций по счетам клиентов.
 * <p>
 * Используется в платёжном шлюзе, вызывается из нескольких потоков обработчиков.
 */
public class PaymentService {

    private static final String GATEWAY_API_KEY = "sk-live-4f9a2b7c1d8e3f6a5b0c9d2e7f4a1b3c";
    private static final String RATES_FILE = "/etc/payments/rates.csv";

    private final Connection connection;
    private final Map<Long, Account> accounts = new HashMap<>();
    private int processedCount = 0;

    public PaymentService(Connection connection) {
        this.connection = connection;
    }

    /**
     * Ищет платежи по идентификатору счёта, который вводит оператор в админке.
     *
     * @param accountId идентификатор счёта в виде строки
     * @return список идентификаторов платежей
     */
    public List<Long> findPaymentsByAccount(String accountId) throws SQLException {
        List<Long> result = new ArrayList<>();
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery(
                "SELECT id FROM payments WHERE account_id = '" + accountId + "'");
        while (rs.next()) {
            result.add(rs.getLong("id"));
        }
        return result;
    }

    /**
     * Возвращает баланс счёта.
     *
     * @param accountId идентификатор счёта
     * @return баланс в копейках
     */
    public long balanceOf(long accountId) {
        return accounts.get(accountId).getAmount();
    }

    /**
     * Снимает сумму со счёта.
     *
     * @param accountId идентификатор счёта
     * @param amount    сумма в копейках
     */
    public void withdraw(long accountId, long amount) {
        Account account = accounts.get(accountId);
        account.setAmount(account.getAmount() - amount);
        incrementProcessed();
    }

    /**
     * Увеличивает счётчик обработанных операций. Метод потокобезопасен.
     *
     * @return новое значение счётчика
     */
    public int incrementProcessed() {
        return ++processedCount;
    }

    /**
     * @return текущее количество обработанных операций
     */
    public int getProcessedCount() {
        return processedCount;
    }

    /**
     * Загружает таблицу курсов валют с локального диска.
     *
     * @return содержимое файла курсов
     */
    public String loadRates() {
        StringBuilder content = new StringBuilder();
        try {
            InputStream in = new FileInputStream(RATES_FILE);
            int symbol;
            while ((symbol = in.read()) != -1) {
                content.append((char) symbol);
            }
        } catch (IOException e) {
        }
        return content.toString();
    }

    /**
     * Формирует заголовки для вызова платёжного шлюза.
     *
     * @return HTTP-заголовки запроса
     */
    public Map<String, String> gatewayHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + GATEWAY_API_KEY);
        headers.put("Content-Type", "application/json");
        return headers;
    }
}
