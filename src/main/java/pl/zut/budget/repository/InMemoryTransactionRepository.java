package pl.zut.budget.repository;

import pl.zut.budget.exception.TransactionNotFoundException;
import pl.zut.budget.model.Transaction;
import java.util.List;
import java.util.Objects;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final Repository<Transaction, Long> transactions = new InMemoryRepository<>();

    @Override
    public void add(Transaction transaction) {
        Objects.requireNonNull(transaction, "transaction");
        transactions.add(transaction.id(), transaction);
    }

    @Override
    public Transaction findById(long id) {
        Transaction found = transactions.findById(id);
        if (found == null) {
            throw new TransactionNotFoundException(id);
        }
        return found;
    }

    @Override
    public List<Transaction> findAll() {
        return transactions.findAll();
    }

    @Override
    public boolean remove(long id) {
        return transactions.remove(id);
    }

    @Override
    public int count() {
        return transactions.count();
    }
}