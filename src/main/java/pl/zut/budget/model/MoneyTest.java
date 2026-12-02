package pl.zut.budget.model;

public class MoneyTest {
    public static void main(String[] args){
        IO.println(Money.of("12,5", "PLN"));
        IO.println(Money.of("12,5", "PLN").equals(Money.of("12,50", "PLN")));
        IO.println(Money.of("1 200,00", "PLN").minus(Money.of("12,5", "PLN")).amount());
        IO.println(Money.of("-0,01", "PLN").isNegative());
        //IO.println(Money.of("10", "zł"));
        //IO.println(Money.of("1", "PLN").plus(Money.of("1", "EUR")));
        IO.println(Category.FOOD);
        IO.println(Category.FOOD.getLabel());
    }
}
