package id.ac.unpas.rental_lancar_jaya.dao;

import id.ac.unpas.rental_lancar_jaya.model.Kendaraan;
import java.sql.SQLException;
import java.util.List;

public interface KendaraanDao {

    List<Kendaraan> findAll() throws SQLException;

    List<Kendaraan> findTersedia() throws SQLException;

    Kendaraan findById(int idKendaraan) throws SQLException;

    int insert(Kendaraan kendaraan) throws SQLException;

    boolean update(Kendaraan kendaraan) throws SQLException;

    boolean updateStatus(int idKendaraan, String status) throws SQLException;

    boolean delete(int idKendaraan) throws SQLException;
}