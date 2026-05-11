package minikd1;


public class StandardAccount extends Account {

    public StandardAccount(Person owner, double balance) {
        super(owner, balance);
    }

    @Override
    public void withdraw(double amount) {

        if (amount > getBalance())
            throw new IllegalArgumentException("Insufficient funds in the account. Actual balance is: " + getBalance());
        setBalance(getBalance()-amount);
    }
}
