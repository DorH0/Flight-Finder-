package com.hit.IDao;

import java.util.List;

public interface IDao<T> {
    void save(T entity);
    void delete(T entity);
    T restore(String id);
    List<T> getAll();
}