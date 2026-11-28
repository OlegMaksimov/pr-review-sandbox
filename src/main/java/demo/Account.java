package demo;

/**
 * Счёт клиента в платёжном сервисе.
 */
public class Account {

    private final long id;
    private final String owner;
    private long amount;

    public Account(long id, String owner, long amount) {
        this.id = id;
        this.owner = owner;
        this.amount = amount;
    }

    public long getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }
}
