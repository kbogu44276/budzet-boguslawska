package pl.zut.budget.model;

import java.time.LocalDate;

public sealed interface Transaction permits Expense, Income, Transfer {

    long id();

    LocalDate date();

    Money amount();

    String description();

    // przelew między własnymi kontami nie zmienia salda
    default Money signedAmount() {
        return switch (this) {
            case Income _ -> amount();
            case Expense _ -> amount().negate();     // kwota z minusem: negate()
            case Transfer _ -> Money.of("0", amount().currency());
        };
    }
}