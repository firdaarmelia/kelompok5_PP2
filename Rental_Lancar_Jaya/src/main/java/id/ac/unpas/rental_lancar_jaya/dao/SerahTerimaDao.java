package id.ac.unpas.rental_lancar_jaya.dao;

import id.ac.unpas.rental_lancar_jaya.model.SerahTerima;
import java.sql.SQLException;
import java.util.List;

public interface SerahTerimaDao {
    List<SerahTerima> findAll() throws SQLException;
    void simpan(SerahTerima s) throws SQLException;
}