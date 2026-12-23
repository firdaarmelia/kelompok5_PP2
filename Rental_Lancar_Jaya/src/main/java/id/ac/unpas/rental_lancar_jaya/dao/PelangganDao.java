package id.ac.unpas.rental_lancar_jaya.dao;

import id.ac.unpas.rental_lancar_jaya.model.Pelanggan;
import java.sql.SQLException;
import java.util.List;

public interface PelangganDao {

    List<Pelanggan> findAll() throws SQLException;

    Pelanggan findById(int idPelanggan) throws SQLException;

    int insert(Pelanggan pelanggan) throws SQLException;

    boolean update(Pelanggan pelanggan) throws SQLException;

    boolean delete(int idPelanggan) throws SQLException;
}