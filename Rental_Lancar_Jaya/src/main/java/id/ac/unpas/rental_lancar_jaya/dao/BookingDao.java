package id.ac.unpas.rental_lancar_jaya.dao;

import id.ac.unpas.rental_lancar_jaya.model.Booking;
import java.sql.SQLException;
import java.util.List;

public interface BookingDao {

    List<Booking> findAll() throws SQLException;

    List<Booking> findByStatus(String status) throws SQLException;

    Booking findById(int idBooking) throws SQLException;

    int insert(Booking booking) throws SQLException;

    boolean updateStatus(int idBooking, String status) throws SQLException;

    boolean delete(int idBooking) throws SQLException;
}