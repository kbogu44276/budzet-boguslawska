package pl.zut.budget;

import pl.zut.budget.model.Category;
import pl.zut.budget.model.Money;
import pl.zut.budget.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Punkt startowy projektu. Na razie transakcje są trzymane jako napisy w tablicy.
 * Na LB02 zastąpisz to klasami z pakietu {@code model}.
 */
public class Main {

    private static final String CURRENCY = "PLN";
    private static final List<Transaction> transactions = new ArrayList<>();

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
                case "0" -> running = false;
                default -> IO.println("Nieznana opcja: " + choice);
            }
        }
        IO.println("Do zobaczenia.");
    }

    private static void addSamples() {
        transactions.add(new Transaction(LocalDate.of(2026,10,1), Money.of("5200,00","PLN"), Category.SALARY, "Wynagrodzenie"));
        transactions.add(new Transaction(LocalDate.of(2026,10,2), Money.of("-45,90","PLN"), Category.FOOD, "Biedronka"));
        transactions.add(new Transaction(LocalDate.of(2026,10,5), Money.of("-120,00","PLN"), Category.TRANSPORT, "Orlen"));
    }

    private static void printMenu() {
        IO.println("""

                1. Dodaj transakcję
                2. Lista transakcji
                3. Suma
                0. Wyjście""");
    }


    private static void add() {
        try {
            String date = IO.readln("Data (RRRR-MM-DD): ");
            String amount = IO.readln("Kwota (np. -45,90): ");

            Category[] categories = Category.values();

            IO.println("Wybierz kategorię numerem:");
            for (int i = 0; i < categories.length; i++) {
                IO.println((i + 1) + ". " + categories[i].getLabel());
            }
            int numer = Integer.parseInt(IO.readln("> "));
            Category category = categories[numer - 1];
            String description = IO.readln("Opis: ");

            Transaction t = new Transaction(
                    LocalDate.parse(date),
                    Money.of(amount, CURRENCY),
                    category,
                    description
            );
            transactions.add(t);
            IO.println("Dodano transakcję.");
        } catch (RuntimeException e) {
            IO.println("Nie dodano transakcji: " + e.getMessage());
        }
    }


    private static void list() {
        for (Transaction t : transactions){
            IO.println(t);
        }
    }

    private static void sum() {
        // TODO policz sumę kwot (uwaga: przecinek jako separator dziesiętny)
        Money income = Money.of("0",CURRENCY);
        Money expenses = Money.of("0",CURRENCY);

        for(Transaction t : transactions){
            Money kwota = t.getAmount();

            if(kwota.isNegative()){
                expenses = expenses.minus(kwota);
            }else {
                income = income.plus(kwota);
            }
        }

        Money saldo = income.minus(expenses);
        IO.println("Wpływy: " + income.amount() + " " + CURRENCY);
        IO.println("Wydatki: " + expenses.amount() + " " + CURRENCY);
        IO.println("Saldo:   " + saldo.amount() + " " + CURRENCY);
    }
}
