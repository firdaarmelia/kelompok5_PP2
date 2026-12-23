package id.ac.unpas.rental_lancar_jaya.dao.impl;

import id.ac.unpas.rental_lancar_jaya.dao.BookingDao;
import id.ac.unpas.rental_lancar_jaya.model.Booking;
import id.ac.unpas.rental_lancar_jaya.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BookingDaoImpl implements BookingDao {

    private static final String BASE_SELECT =
            "SELECT b.id_booking, b.id_pelanggan, p.nama_pelanggan, "
            + "b.id_kendaraan, CONCAT(k.plat_nomor, ' - ', k.merk_tipe) AS info_kendaraan, "
            + "b.id_pengguna, b.tgl_mulai, b.tgl_selesai, b.total_estimasi, b.status_booking "
            + "FROM booking b "
            + "LEFT JOIN pelanggan p ON b.id_pelanggan = p.id_pelanggan "
            + "LEFT JOIN kendaraan k ON b.id_kendaraan = k.id_kendaraan ";

    @Override
    public List<Booking> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY b.id_booking DESC";
        List<Booking> list = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<Booking> findByStatus(String status) throws SQLException {
        String sql = BASE_SELECT + "WHERE b.status_booking = ? ORDER BY b.id_booking DESC";
        List<Booking> list = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public Booking findById(int idBooking) throws SQLException {
        String sql = BASE_SELECT + "WHERE b.id_booking = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBooking);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public int insert(Booking booking) throws SQLException {
        String sql = "INSERT INTO booking (id_pelanggan, id_kendaraan, id_pengguna, "
                + "tgl_mulai, tgl_selesai, total_estimasi, status_booking) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, booking.getIdPelanggan());
            ps.setInt(2, booking.getIdKendaraan());
            ps.setInt(3, booking.getIdPengguna());
            ps.setDate(4, booking.getTanggalMulai() != null ? Date.valueOf(booking.getTanggalMulai()) : null);
            ps.setDate(5, booking.getTanggalSelesai() != null ? Date.valueOf(booking.getTanggalSelesai()) : null);
            ps.setDouble(6, booking.getTotalBiaya());
            ps.setString(7, normalizeStatus(booking.getStatusBooking()));

            int affected = ps.executeUpdate();
            if (affected == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    booking.setIdBooking(id);
                    return id;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean updateStatus(int idBooking, String status) throws SQLException {
        String sql = "UPDATE booking SET status_booking = ? WHERE id_booking = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, normalizeStatus(status));
            ps.setInt(2, idBooking);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idBooking) throws SQLException {
        String sql = "DELETE FROM booking WHERE id_booking = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBooking);
            return ps.executeUpdate() > 0;
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        int id = rs.getInt("id_booking");
        b.setIdBooking(id);
        b.setKodeBooking("BK-" + id);
        b.setIdPelanggan(rs.getInt("id_pelanggan"));
        b.setNamaPelanggan(rs.getString("nama_pelanggan"));
        b.setIdKendaraan(rs.getInt("id_kendaraan"));
        b.setInfoKendaraan(rs.getString("info_kendaraan"));
        b.setIdPengguna(rs.getInt("id_pengguna"));

        Date tglMulai = rs.getDate("tgl_mulai");
        Date tglSelesai = rs.getDate("tgl_selesai");
        if (tglMulai != null) {
            b.setTanggalMulai(tglMulai.toLocalDate());
        }
        if (tglSelesai != null) {
            b.setTanggalSelesai(tglSelesai.toLocalDate());
        }
        if (b.getTanggalMulai() != null && b.getTanggalSelesai() != null) {
            long days = ChronoUnit.DAYS.between(b.getTanggalMulai(), b.getTanggalSelesai());
            b.setDurasiHari((int) Math.max(days, 0));
        }

        double total = rs.getDouble("total_estimasi");
        b.setTotalBiaya(total);
        b.setTarifPerHari(b.getDurasiHari() > 0 ? total / b.getDurasiHari() : total);
        b.setUangMuka(0);
        b.setStatusBooking(rs.getString("status_booking"));
        return b;
    }

    private String normalizeStatus(String status) {
        if (status == null) {
            return "AKTIF";
        }
        String upper = status.trim().toUpperCase();
        if ("DIBATALKAN".equals(upper) || "BATAL".equals(upper)) {
            return "BATAL";
        }
        if ("BOOKED".equals(upper) || "AKTIF".equals(upper)) {
            return "AKTIF";
        }
        return upper;
    }
}