package minikd1;

public class Main {
    public static void main(String[] args) {
        Person p1 = new Person(19,"Alex");
        StandardAccount own1 = new StandardAccount(p1,500.0);
        own1.withdraw(400);
        System.out.println("The withdrawal was successful. Thanks for operation, " + p1.getName() + "." + "\nYour actual balance is: " + own1.getBalance());
        try {
            own1.withdraw(200);
            System.out.println("The withdrawal was successful. Your actual balance is: " + own1.getBalance());
        }
        catch (IllegalArgumentException e)
        {
            System.out.println("Oops, we catch the mistake: " +e.getMessage());
        }
        System.out.println("The program has been successfully completed! ");
    }
}
