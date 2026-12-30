package id.ac.unpas.rental_lancar_jaya.dao;

import id.ac.unpas.rental_lancar_jaya.model.Pengembalian;
import java.sql.SQLException;
import java.util.List;

public interface PengembalianDao {
    List<Pengembalian> findAll() throws SQLException;
    void prosesPengembalian(Pengembalian p) throws SQLException;
}