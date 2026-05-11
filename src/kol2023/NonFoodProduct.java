package kol2023;

public class NonFoodProduct extends Product {
    private Double[] prices;
    public NonFoodProduct(String name,Double[] prices) {
        super(name);
        this.prices=prices;
    }

    @Override
    public double getPrice(int year, int month) {
        if (month<1 || month>12 || year <2010)
            throw new IndexOutOfBoundsException("Incorrect date: " + month + "." + year);

        int index = (year - 2010) *12 +(month-1);

        if (index >= prices.length)
            throw new IndexOutOfBoundsException("No data is available for this period");
        return prices[index];
    }



}
