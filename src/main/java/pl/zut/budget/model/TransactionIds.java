package pl.zut.budget.model;

public class TransactionIds {
    private static long nextId = 1;

    static long next() {
        return nextId++;
    }
}
