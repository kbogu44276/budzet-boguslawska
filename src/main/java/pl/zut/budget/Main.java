package pl.zut.budget;

import pl.zut.budget.model.Category;
import pl.zut.budget.model.Money;
import pl.zut.budget.model.Transaction;
import pl.zut.budget.model.Income;
import pl.zut.budget.model.Expense;
import pl.zut.budget.model.Transfer;
import pl.zut.budget.repository.TransactionRepository;
import pl.zut.budget.repository.InMemoryTransactionRepository;
import pl.zut.budget.exception.AppException;
import pl.zut.budget.exception.ValidationException;
import pl.zut.budget.exception.TransactionNotFoundException;
import pl.zut.budget.service.ReportService;


import java.time.format.DateTimeParseException;
import java.util.List;
import java.time.LocalDate;

public class Main {

    private static final String CURRENCY = "PLN";
    //private static final List<Transaction> transactions = new ArrayList<>();
    private static final TransactionRepository repository = new InMemoryTransactionRepository();
    private static final ReportService reports = new ReportService(repository);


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
            try {
                switch (choice.strip()) {
                    case "1" -> add();
                    case "2" -> list();
                    case "3" -> sum();
                    case "4" -> find();
                    case "5" -> remove();
                    case "6" -> report();
                    case "0" -> running = false;
                    default -> IO.println("Nieznana opcja: " + choice);
                }
            } catch (AppException e) {
                IO.println("Błąd: " + e.getMessage());

            } catch (RuntimeException e) {
                IO.println("Błąd programu. Zgłoś go prowadzącemu.");
                e.printStackTrace(System.err);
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
                6. Raporty
                0. Wyjście""");
    }

    private static void add() {
        String type = read("Typ (1 przychód, 2 wydatek, 3 przelew): ");
        if (!type.equals("1") && !type.equals("2") && !type.equals("3")) {
            throw new ValidationException(List.of("Nieznany typ: " + type));
        }
        LocalDate date = readDate();
        Money amount = Money.of(read("Kwota (np. 45,90): "), CURRENCY);
        Transaction t = switch (type) {
            case "1" -> Income.of(date, amount, readCategory(), read("Opis: "));
            case "2" -> Expense.of(date, amount, readCategory(), read("Opis: "));
            case "3" -> Transfer.of(date, amount, read("Z konta: "), read("Na konto: "), read("Opis: "));
            default -> throw new ValidationException(List.of("Nieznany typ: " + type));
        };
        repository.add(t);
    }

    private static String read(String prompt) {
        String text = IO.readln(prompt);
        if (text == null) {
            throw new ValidationException(List.of("Przerwano wpisywanie danych"));
        }
        return text.strip();
    }

    private static LocalDate readDate() {
        String text = read("Data (RRRR-MM-DD): ");
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new ValidationException(List.of("Zła data: " + text), e);
        }
    }

    private static Category readCategory() {
        Category[] all = Category.values();
        for (int i = 0; i < all.length; i++) {
            IO.println((i + 1) + ". " + all[i].getLabel());
        }
        String text = read("Kategoria (numer): ");
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(List.of("Zły numer kategorii: " + text), e);
        }
        if (number < 1 || number > all.length) {
            throw new ValidationException(List.of("Kategoria spoza zakresu 1-" + all.length));
        }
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

    private static long readId() {
        String text = read("Id transakcji: ");
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(List.of("Zły numer transakcji: " + text), e);
        }
    }

    private static void find() {
        Transaction t = repository.findById(readId());
        IO.println(TransactionFormatter.describe(t));
    }

    private static void remove() {
        long id = readId();
        if (!repository.remove(id)) {
            throw new TransactionNotFoundException(id);
        }
        IO.println("Usunięto transakcję: " + id);
    }
    private static void report() {
        String kind = read("Raport (1 data, 2 kategoria wydatku, 3 największe wydatki, 4 opis): ");
        List<Transaction> result = switch (kind) {
            case "1" -> reports.byDate();
            case "2" -> reports.expenses(readCategory());
            case "3" -> reports.topExpenses(readLimit());
            case "4" -> reports.byDescription();
            default -> throw new ValidationException(List.of("Nieznany raport: " + kind));
        };
        if (result.isEmpty()) {
            IO.println("Brak wyników.");
        }
        for (Transaction t : result) {
            IO.println(TransactionFormatter.describe(t));
        }
    }

    private static int readLimit() {
        String text = read("Ile wyników: ");
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(List.of("Zła liczba wyników: " + text), e);
        }
    }
}
