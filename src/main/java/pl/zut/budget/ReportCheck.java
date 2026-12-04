package pl.zut.budget;

import pl.zut.budget.exception.ValidationException;
import pl.zut.budget.model.*;
import pl.zut.budget.repository.*;
import pl.zut.budget.service.ReportService;
import java.time.LocalDate;
import java.util.List;

public class ReportCheck {
    public static void main(String[] args) {
        TransactionRepository repository = new InMemoryTransactionRepository();
        ReportService reports = new ReportService(repository);
        IO.println("Puste: " + reports.byDate());
        repository.add(new Expense(80, LocalDate.of(2026, 10, 5),
                Money.of("120,00", "PLN"), Category.TRANSPORT, "Orlen"));
        repository.add(new Income(10, LocalDate.of(2026, 10, 1),
                Money.of("5200,00", "PLN"), Category.SALARY, "Wynagrodzenie"));
        repository.add(new Expense(30, LocalDate.of(2026, 10, 2),
                Money.of("45,90", "PLN"), Category.FOOD, "Biedronka"));
        repository.add(new Transfer(90, LocalDate.of(2026, 10, 6),
                Money.of("500,00", "PLN"), "ROR", "Oszczędności", "Na wakacje"));
        repository.add(new Expense(20, LocalDate.of(2026, 10, 2),
                Money.of("45,90", "PLN"), Category.FOOD, "Kawa"));
        IO.println("Dodawanie: " + ids(repository.findAll()));
        IO.println("Data: " + ids(reports.byDate()));
        IO.println("Opis: " + ids(reports.byDescription()));
        IO.println("Jedzenie: " + ids(reports.expenses(Category.FOOD)));
        IO.println("Zdrowie: " + ids(reports.expenses(Category.HEALTH)));
        IO.println("Top 2: " + ids(reports.topExpenses(2)));
        IO.println("Top 10: " + ids(reports.topExpenses(10)));
        IO.println("Top 0: " + ids(reports.topExpenses(0)));
        try {
            reports.topExpenses(-1);
        } catch (ValidationException e) {
            IO.println("Limit: " + e.getMessage());
        }
        List<Transaction> old = reports.byDate();
        try {
            old.clear();
        } catch (UnsupportedOperationException e) {
            IO.println("Raport nie pozwala na zmiany");
        }
        repository.remove(30);
        IO.println("Stary raport: " + ids(old));
        IO.println("Nowy raport: " + ids(reports.byDate()));
        IO.println("Repo po raportach: " + ids(repository.findAll()));
    }

    private static List<Long> ids(List<Transaction> transactions) {
        return transactions.stream().map(Transaction::id).toList();
    }
}