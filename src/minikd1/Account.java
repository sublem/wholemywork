package minikd1;

public abstract class Account {
    private final Person owner;
    private double balance;

    public Account(Person owner, double balance) {
        this.owner = owner;
        this.balance = balance;
    }

    public double getBalance() {
        return balance;
    }

    public Person getOwner() {
        return owner;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
    public abstract void withdraw(double amount);
}

