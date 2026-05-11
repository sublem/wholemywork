package kol2023;

public class Main {
    static void main(String[] args) {
        Double[] soapPrices = {10.5, 11.0, 12.5, 13.0};
        NonFoodProduct soap = new NonFoodProduct("Soap",soapPrices);

        System.out.println("Цена в марте 2010: " + soap.getPrice(2010, 3));

        try {
            System.out.println("Цена в декабре 2010: " + soap.getPrice(2010, 5));
        }
        catch (IndexOutOfBoundsException e)
        {
            System.out.println("Oops, we catch the mistake: " +e.getMessage());
        }
        System.out.println("The program has been successfully completed! ");
    }
}
