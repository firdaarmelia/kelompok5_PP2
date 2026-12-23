package id.ac.unpas.rental_lancar_jaya.dao;

import id.ac.unpas.rental_lancar_jaya.model.JenisKendaraan;
import java.sql.SQLException;
import java.util.List;

public interface JenisKendaraanDao {

    List<JenisKendaraan> findAll() throws SQLException;

    JenisKendaraan findById(int idJenis) throws SQLException;

    int insert(JenisKendaraan jenis) throws SQLException;

    boolean update(JenisKendaraan jenis) throws SQLException;

    boolean delete(int idJenis) throws SQLException;
}