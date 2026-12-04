package pl.zut.budget.model;

import pl.zut.budget.exception.ValidationException;
import java.time.LocalDate;
import java.util.List;

public record Transfer(long id, LocalDate date, Money amount, String from, String to, String description)
        implements Transaction {
    public Transfer {
        List<String> errors = TransactionValidation.transfer(date, amount, from, to, description);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        from = from.strip();
        to = to.strip();
        description = description.strip();
    }

    public static Transfer of(LocalDate date, Money amount, String from, String to, String description) {
        return new Transfer(TransactionIds.next(), date, amount, from, to, description);
    }
}