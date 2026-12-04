package pl.zut.budget.repository;

import pl.zut.budget.model.Transaction;
import pl.zut.budget.exception.TransactionNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final List<Transaction> transactions = new ArrayList<>();

    @Override
    public void add(Transaction transaction) {
        // uzupełnij: dodaj do transactions obiekt sprawdzony przez Objects.requireNonNull
        transactions.add(Objects.requireNonNull(transaction, "transaction"));
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    @Override
    public Transaction findById(long id) {
        for (Transaction t : transactions) {
            // uzupełnij: jeśli id obiektu zgadza się z parametrem, zwróć obiekt
            if (t.id() == id) return t;
        }
        throw new TransactionNotFoundException(id);
    }

    @Override
    public boolean remove(long id) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).id() == id) {
                transactions.remove(i);
                return true;
            }
        }
        return false;
    }
}