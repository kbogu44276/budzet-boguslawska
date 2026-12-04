package pl.zut.budget.model;

import pl.zut.budget.exception.ValidationException;
import java.time.LocalDate;
import java.util.List;

public record Expense(long id, LocalDate date, Money amount, Category category, String description)
        implements Transaction {
    public Expense {
        List<String> errors = TransactionValidation.categorized(date, amount, category, description);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        description = description.strip();
    }

    public static Expense of(LocalDate date, Money amount, Category category, String description) {
        return new Expense(TransactionIds.next(), date, amount, category, description);
    }
}