package pl.zut.budget.model;

import pl.zut.budget.exception.ValidationException;
import java.time.LocalDate;
import java.util.List;

public record Income(long id, LocalDate date, Money amount, Category category, String description)
        implements Transaction {
    public Income {
        List<String> errors = TransactionValidation.categorized(date, amount, category, description);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        description = description.strip();
    }

    public static Income of(LocalDate date, Money amount, Category category, String description) {
        return new Income(TransactionIds.next(), date, amount, category, description);
    }
}