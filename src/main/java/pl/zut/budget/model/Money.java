package pl.zut.budget.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {
    public Money{
        Objects.requireNonNull(amount, "amount");
        if (currency == null || !currency.matches("[A-Z]{3}"))
            throw new IllegalArgumentException("Niepoprawna waluta:"+ currency);
        amount = amount.setScale(2, RoundingMode.HALF_EVEN);
    }
    public static Money of(String text, String currency){
        return new Money(new BigDecimal(text.replace(" ","").replace(',','.')), currency);
    }

    private void currencySame(Money other){
        if(!other.currency().equals(this.currency)){
            throw new IllegalArgumentException("Różne waluty. Waluta 1: "+this.currency+". Waluta 2: "+ other.currency());
        }
    }
    public Money plus(Money other){
        currencySame(other);
        BigDecimal suma = this.amount.add(other.amount());
        return new Money(suma, this.currency);
    }

    public Money minus(Money other){
        currencySame(other);
        BigDecimal suma = this.amount.subtract(other.amount());
        return new Money(suma, this.currency);
    }
    public boolean isNegative(){
        return amount.signum() < 0;
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public Money negate() {
        return new Money(amount.negate(), currency);
    }


}


