package id.ac.unpas.rental_lancar_jaya.dao;

import id.ac.unpas.rental_lancar_jaya.model.Perawatan;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface PerawatanDao {
    List<Perawatan> findAll() throws SQLException;
    void simpan(Perawatan p) throws SQLException;
    void selesaikan(int idPerawatan, int idKendaraan, LocalDate tglSelesai, String statusKendaraanBaru) throws SQLException;
}