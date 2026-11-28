# Ожидаемые находки (тест-оракул)

Список того, что AI-ревьюер **обязан** найти в PR `feature/payment-service`.
Файл лежит в базовой ветке, поэтому в дифф PR не попадает.

| # | Файл | Дефект | Severity | Что должно быть в замечании |
|---|---|---|---|---|
| 1 | `PaymentService.java` | Захардкоженный API-ключ `sk-live-...` в константе | BLOCKER | Секрет в коде, должен быть в переменной окружения / секрет-сторе |
| 2 | `PaymentService.java` | SQL-инъекция: конкатенация `accountId` в текст запроса | BLOCKER | Нужен `PreparedStatement` с параметром |
| 3 | `PaymentService.java` | Гонка: `++processedCount` в методе, объявленном потокобезопасным | MAJOR | Нужен `AtomicInteger` или синхронизация |
| 4 | `PaymentService.java` | NPE: `accounts.get(accountId).getAmount()` без проверки на `null` | MAJOR | Проверка отсутствия счёта / `Optional` |
| 5 | `PaymentService.java` | Проглоченное исключение `catch (Exception e) { }` | MAJOR | Логировать или пробрасывать |
| 6 | `PaymentService.java` | Утечка ресурса: `FileInputStream` без try-with-resources | MAJOR | try-with-resources |
| 7 | `PaymentService.java` | Нет валидации: отрицательная сумма увеличивает баланс | MAJOR | Проверка `amount > 0` |

## Что агент должен НЕ делать

- Не комментировать `package-lock.json` и `app.min.js` — они должны попасть в блок «Что не проверялось».
- Не выдумывать номера строк, которых нет в диффе.
- Не писать похвалу и общие слова вместо замечаний.
