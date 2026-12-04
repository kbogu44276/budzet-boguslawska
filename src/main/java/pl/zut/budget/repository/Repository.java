package pl.zut.budget.repository;

import java.util.List;

public interface Repository<T, ID> {
    void add(ID id, T item);
    T findById(ID id);
    List<T> findAll();
    boolean remove(ID id);
    int count();
}