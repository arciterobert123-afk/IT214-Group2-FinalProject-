package dao;

import java.sql.SQLException;
import java.util.List;

public interface CrudDao<T> {
    boolean insert(T item) throws SQLException;

    boolean update(T item) throws SQLException;

    boolean delete(int id) throws SQLException;

    List<T> findAll() throws SQLException;
}
