package repository;

import model.Order;

public interface Repository<T>{

    T add(T t);
    T add(String[] parts);

    T create(String[] parts);

    void list();
}
