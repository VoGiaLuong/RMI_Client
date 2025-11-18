import java.io.Serializable;

public class Account implements Serializable {
    private String accountNo;
    private String ownerName;
    private String pin;
    private double balance;

    public Account(String accountNo, String ownerName, String pin, double balance) {
        this.accountNo = accountNo;
        this.ownerName = ownerName;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getPin() {
        return pin;
    }

    public synchronized double getBalance() {
        return balance;
    }

    public synchronized void setBalance(double balance) {
        this.balance = balance;
    }
}