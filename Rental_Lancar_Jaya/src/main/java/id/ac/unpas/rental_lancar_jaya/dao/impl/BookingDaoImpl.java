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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BookingDaoImpl implements BookingDao {

    private static final String BASE_SELECT =
            "SELECT b.id_booking, b.kode_booking, b.id_pelanggan, p.nama_lengkap AS nama_pelanggan, "
            + "b.id_kendaraan, CONCAT(k.plat_nomor, ' - ', k.merek, ' ', k.model) AS info_kendaraan, "
            + "b.id_pengguna, b.tanggal_booking, b.tanggal_mulai, b.tanggal_selesai, "
            + "b.durasi_hari, b.tarif_per_hari, b.total_biaya, b.uang_muka, b.status_booking, b.created_at "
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
        String sql = "INSERT INTO booking (kode_booking, id_pelanggan, id_kendaraan, id_pengguna, "
                + "tanggal_booking, tanggal_mulai, tanggal_selesai, durasi_hari, tarif_per_hari, "
                + "total_biaya, uang_muka, status_booking) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, booking.getKodeBooking());
            ps.setInt(2, booking.getIdPelanggan());
            ps.setInt(3, booking.getIdKendaraan());
            ps.setInt(4, booking.getIdPengguna());
            ps.setDate(5, booking.getTanggalBooking() != null ? Date.valueOf(booking.getTanggalBooking()) : null);
            ps.setDate(6, booking.getTanggalMulai() != null ? Date.valueOf(booking.getTanggalMulai()) : null);
            ps.setDate(7, booking.getTanggalSelesai() != null ? Date.valueOf(booking.getTanggalSelesai()) : null);
            ps.setInt(8, booking.getDurasiHari());
            ps.setDouble(9, booking.getTarifPerHari());
            ps.setDouble(10, booking.getTotalBiaya());
            ps.setDouble(11, booking.getUangMuka());
            ps.setString(12, booking.getStatusBooking());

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

            ps.setString(1, status);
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
        b.setIdBooking(rs.getInt("id_booking"));
        b.setKodeBooking(rs.getString("kode_booking"));
        b.setIdPelanggan(rs.getInt("id_pelanggan"));
        b.setNamaPelanggan(rs.getString("nama_pelanggan"));
        b.setIdKendaraan(rs.getInt("id_kendaraan"));
        b.setInfoKendaraan(rs.getString("info_kendaraan"));
        b.setIdPengguna(rs.getInt("id_pengguna"));

        Date tglBooking = rs.getDate("tanggal_booking");
        if (tglBooking != null) {
            b.setTanggalBooking(tglBooking.toLocalDate());
        }
        Date tglMulai = rs.getDate("tanggal_mulai");
        if (tglMulai != null) {
            b.setTanggalMulai(tglMulai.toLocalDate());
        }
        Date tglSelesai = rs.getDate("tanggal_selesai");
        if (tglSelesai != null) {
            b.setTanggalSelesai(tglSelesai.toLocalDate());
        }

        b.setDurasiHari(rs.getInt("durasi_hari"));
        b.setTarifPerHari(rs.getDouble("tarif_per_hari"));
        b.setTotalBiaya(rs.getDouble("total_biaya"));
        b.setUangMuka(rs.getDouble("uang_muka"));
        b.setStatusBooking(rs.getString("status_booking"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            b.setCreatedAt(created.toLocalDateTime());
        }
        return b;
    }
}