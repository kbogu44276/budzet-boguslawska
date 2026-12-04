package pl.zut.budget;

import pl.zut.budget.model.Category;
import pl.zut.budget.model.Money;
import pl.zut.budget.model.Transaction;
import pl.zut.budget.model.Income;
import pl.zut.budget.model.Expense;
import pl.zut.budget.model.Transfer;
import pl.zut.budget.repository.TransactionRepository;
import pl.zut.budget.repository.InMemoryTransactionRepository;

import java.time.LocalDate;

/**
 * Punkt startowy projektu. Na razie transakcje są trzymane jako napisy w tablicy.
 * Na LB02 zastąpisz to klasami z pakietu {@code model}.
 */
public class Main {

    private static final String CURRENCY = "PLN";
    //private static final List<Transaction> transactions = new ArrayList<>();
    private static final TransactionRepository repository = new InMemoryTransactionRepository();

    public static void main(String[] args) {
        addSamples();
        IO.println("Budżet");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = IO.readln("> ");
            if (choice == null) {
                break;
            }
            switch (choice.strip()) {
                case "1" -> add();
                case "2" -> list();
                case "3" -> sum();
                case "4" -> find();
                case "5" -> remove();
                case "0" -> running = false;
                default -> IO.println("Nieznana opcja: " + choice);
            }
        }
        IO.println("Do zobaczenia.");
    }

    private static void addSamples() {
        repository.add(Income.of(LocalDate.of(2026, 10, 1), Money.of("5200,00", CURRENCY), Category.SALARY, "Wynagrodzenie"));
        repository.add(Expense.of(LocalDate.of(2026, 10, 2), Money.of("45,90", CURRENCY), Category.FOOD, "Biedronka"));
        repository.add(Expense.of(LocalDate.of(2026, 10, 5), Money.of("120,00", CURRENCY), Category.TRANSPORT, "Orlen"));
        repository.add(Transfer.of(LocalDate.of(2026, 10, 6), Money.of("500,00", CURRENCY), "ROR", "Oszczędności", "Na wakacje"));
    }

    private static void printMenu() {
        IO.println("""

                1. Dodaj transakcję
                2. Lista transakcji
                3. Suma
                4. Znajdź transakcję po id
                5. Usuń transakcję po id
                0. Wyjście""");
    }

    private static void add() {
        try {
            String type = IO.readln("Typ (1 przychód, 2 wydatek, 3 przelew): ").strip();
            LocalDate date = LocalDate.parse(IO.readln("Data (RRRR-MM-DD): "));
            Money amount = Money.of(IO.readln("Kwota (np. 45,90): "), CURRENCY);
            Transaction t = switch (type) {
                case "1" -> Income.of(date, amount, readCategory(), IO.readln("Opis: "));
                case "2" -> Expense.of(date, amount, readCategory(), IO.readln("Opis: "));
                case "3" -> Transfer.of(date, amount, IO.readln("Z konta: "), IO.readln("Na konto: "), IO.readln("Opis: "));
                default -> throw new IllegalArgumentException("Nieznany typ: " + type);
            };
            repository.add(t);
        } catch (RuntimeException e) {
            IO.println("Nie dodano transakcji: " + e.getMessage());
        }
    }

    private static Category readCategory() {
        Category[] all = Category.values();
        for (int i = 0; i < all.length; i++) {
            IO.println((i + 1) + ". " + all[i].getLabel());
        }
        int number = Integer.parseInt(IO.readln("Kategoria (numer): ").strip());
        return all[number - 1];
    }

    private static void list() {
        for (Transaction t : repository.findAll()) {
            IO.println(TransactionFormatter.describe(t));
        }
    }

    private static void sum() {
        Money income = Money.of("0", CURRENCY);
        Money expenses = Money.of("0", CURRENCY);
        Money balance = Money.of("0", CURRENCY);
        for (Transaction t : repository.findAll()) {
            switch (t) {
                case Income i -> income = income.plus(i.amount());
                case Expense e -> expenses = expenses.minus(e.amount());
                case Transfer _ -> { }
            }
            balance = balance.plus(t.signedAmount());
        }
        IO.println("Wpływy:  " + income.amount() + " " + CURRENCY);
        IO.println("Wydatki: " + expenses.amount() + " " + CURRENCY);
        IO.println("Saldo:   " + balance.amount() + " " + CURRENCY);
    }

    private static void find() {
        try {
            long id = Long.parseLong(IO.readln("Id transakcji: ").strip());
            Transaction t = repository.findById(id);
            if (t == null) {
                IO.println("Nie znaleziono transakcji: " + id);
            } else {
                IO.println(TransactionFormatter.describe(t));
            }
        } catch (RuntimeException e) {
            IO.println("Nie wyszukano transakcji: " + e.getMessage());
        }
    }

    private static void remove() {
        try {
            long id = Long.parseLong(IO.readln("Id transakcji: ").strip());
            if (repository.remove(id)) {
                IO.println("Usunięto transakcję: " + id);
            } else {
                IO.println("Nie znaleziono transakcji: " + id);
            }
        } catch (RuntimeException e) {
            IO.println("Nie usunięto transakcji: " + e.getMessage());
        }
    }
}
