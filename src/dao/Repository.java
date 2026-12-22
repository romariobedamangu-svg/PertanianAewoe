package dao;

import java.sql.SQLException;
import java.util.List;

// INTERFACE (abstraction): kontrak operasi CRUD
public interface Repository<T> {
    void tambah(T data) throws SQLException;
    void ubah(T data) throws SQLException;
    void hapus(int id) throws SQLException;
    List<T> semua() throws SQLException;
}
