package pl.zut.budget.service;

import pl.zut.budget.exception.ValidationException;
import pl.zut.budget.model.Category;
import pl.zut.budget.model.Expense;
import pl.zut.budget.model.Transaction;
import pl.zut.budget.repository.TransactionRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ReportService {
    private final TransactionRepository repository;

    public ReportService(TransactionRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public List<Transaction> byDescription() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::description)
                        .thenComparingLong(Transaction::id))
                .toList();
    }

    public List<Transaction> byDate() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::date)
                        .thenComparingLong(Transaction::id))
                .toList();
    }

    public List<Transaction> expenses(Category category) {
        Objects.requireNonNull(category);
        return byDate().stream()
                .filter(t -> t instanceof Expense e && e.category() == category )
                .toList();
    }

    public List<Transaction> topExpenses(int n) {
        if (n < 0) {
            throw new ValidationException(List.of("Liczba wyników nie może być ujemna"));
        }
        return repository.findAll().stream()
                .filter(t -> t instanceof Expense)
                .sorted(Comparator.comparing((Transaction t) -> t.amount().amount())
                        .reversed()
                        .thenComparing(Transaction::date)
                        .thenComparingLong(Transaction::id))
                .limit(n)
                .toList();
    }
}