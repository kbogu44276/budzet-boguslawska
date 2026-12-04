package pl.zut.budget;

import pl.zut.budget.exception.TransactionNotFoundException;
import pl.zut.budget.exception.ValidationException;
import pl.zut.budget.model.*;
import pl.zut.budget.repository.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CollectionCheck {
    public static void main(String[] args) {
        TransactionRepository repository = new InMemoryTransactionRepository();
        IO.println("Puste: " + repository.count());
        LocalDate day = LocalDate.of(2026, 10, 6);
        Transaction a = new Income(80, day, Money.of("100", "PLN"), Category.SALARY, "Praca");
        Transaction b = new Expense(10, day, Money.of("5", "PLN"), Category.FOOD, "Kawa");
        Transaction c = new Transfer(30, day, Money.of("20", "PLN"), "ROR", "Oszczędności", "Przelew");
        repository.add(a);
        repository.add(b);
        repository.add(c);
        IO.println("Kolejność: " + ids(repository.findAll()));
        IO.println("Znaleziono ten sam obiekt: " + (repository.findById(10) == b));
        IO.println("Liczba: " + repository.count());
        try {
            repository.add(new Expense(80, day, Money.of("9", "PLN"), Category.FOOD, "Inny wydatek"));
            IO.println("BŁĄD: nadpisano transakcję");
        } catch (ValidationException e) {
            IO.println("Duplikat: " + e.getMessage());
        }
        IO.println("Pierwotna transakcja: " + (repository.findById(80) == a));
        IO.println("Liczba po duplikacie: " + repository.count());
        List<Transaction> snapshot = repository.findAll();
        try {
            snapshot.clear();
            IO.println("BŁĄD: zmieniono kopię");
        } catch (UnsupportedOperationException e) {
            IO.println("Kopia nie pozwala na zmiany");
        }
        IO.println("Usunięto 10: " + repository.remove(10));
        IO.println("Ponownie 10: " + repository.remove(10));
        IO.println("Usunięto 999: " + repository.remove(999));
        IO.println("Po usunięciu: " + ids(repository.findAll()));
        IO.println("Stara kopia: " + ids(snapshot));
        repository.add(b);
        IO.println("Po ponownym dodaniu: " + ids(repository.findAll()));
        try {
            repository.findById(999);
            IO.println("BŁĄD: brak wyjątku");
        } catch (TransactionNotFoundException e) {
            IO.println("Brak: " + e.getMessage());
        }
        try {
            repository.add(null);
            IO.println("BŁĄD: przyjęto null");
        } catch (NullPointerException e) {
            IO.println("Null odrzucony");
        }
        IO.println("Drugie repo: " + new InMemoryTransactionRepository().count());
        Repository<String, String> titles = new InMemoryRepository<>();
        titles.add("ISBN-A", "Java");
        titles.add("ISBN-B", "Sieci");
        IO.println("Inne typy: " + titles.findById("ISBN-B"));
        IO.println("Brak w ogólnym repo: " + (titles.findById("ISBN-X") == null));
    }

    private static List<Long> ids(List<Transaction> transactions) {
        List<Long> result = new ArrayList<>();
        for (Transaction t : transactions) {
            result.add(t.id());
        }
        return result;
    }
}