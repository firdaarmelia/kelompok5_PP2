package id.ac.unpas.rental_lancar_jaya.dao.impl;

import id.ac.unpas.rental_lancar_jaya.dao.PengembalianDao;
import id.ac.unpas.rental_lancar_jaya.model.Pengembalian;
import id.ac.unpas.rental_lancar_jaya.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PengembalianDaoImpl implements PengembalianDao {

    @Override
    public List<Pengembalian> findAll() throws SQLException {
        String sql = """
            SELECT pg.id_kembali, pg.id_booking,
                   CONCAT('BK-', pg.id_booking) AS kode_booking,
                   pl.nama_pelanggan, b.id_kendaraan, k.plat_nomor, k.merk_tipe,
                   b.tgl_selesai, pg.tgl_kembali_aktual, pg.km_akhir,
                   pg.hari_terlambat, pg.total_denda,
                   pg.kondisi_akhir, pg.status_bayar
            FROM pengembalian pg
            JOIN booking b ON pg.id_booking = b.id_booking
            JOIN pelanggan pl ON b.id_pelanggan = pl.id_pelanggan
            JOIN kendaraan k ON b.id_kendaraan = k.id_kendaraan
            ORDER BY pg.id_kembali DESC
            """;

        List<Pengembalian> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pengembalian p = new Pengembalian();
                p.setIdPengembalian(rs.getInt("id_kembali"));
                p.setIdBooking(rs.getInt("id_booking"));
                p.setKodeBooking(rs.getString("kode_booking"));
                p.setNamaPelanggan(rs.getString("nama_pelanggan"));
                p.setIdKendaraan(rs.getInt("id_kendaraan"));
                p.setPlatNomor(rs.getString("plat_nomor"));
                p.setMerkTipe(rs.getString("merk_tipe"));

                Date tglSelesai = rs.getDate("tgl_selesai");
                Date tglKembali = rs.getDate("tgl_kembali_aktual");
                if (tglSelesai != null) {
                    p.setTglSelesaiBooking(tglSelesai.toLocalDate());
                }
                if (tglKembali != null) {
                    p.setTglKembaliAktual(tglKembali.toLocalDate());
                }

                p.setKmAkhir(rs.getInt("km_akhir"));
                p.setHariTerlambat(rs.getInt("hari_terlambat"));
                p.setTotalDenda(rs.getDouble("total_denda"));
                p.setStatusUnit(rs.getString("kondisi_akhir"));
                p.setCatatan(rs.getString("status_bayar"));
                list.add(p);
            }
        }
        return list;
    }

    @Override
    public void prosesPengembalian(Pengembalian p) throws SQLException {
        String sqlInsert = """
            INSERT INTO pengembalian (
                id_booking, tgl_kembali_aktual, km_akhir,
                kondisi_akhir, hari_terlambat, total_denda, status_bayar
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        String sqlUpdateBooking = "UPDATE booking SET status_booking = 'SELESAI' WHERE id_booking = ?";
        String sqlUpdateKendaraan = "UPDATE kendaraan SET kilometer = GREATEST(kilometer, ?), status = ? WHERE id_kendaraan = ?";

        String statusBayar = p.getTotalDenda() > 0 ? "BELUM" : "LUNAS";
        String kondisiAkhir = (p.getStatusUnit() == null || p.getStatusUnit().isBlank())
                ? "TERSEDIA" : p.getStatusUnit().trim();

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, p.getIdBooking());
                    ps.setDate(2, Date.valueOf(p.getTglKembaliAktual()));
                    ps.setInt(3, p.getKmAkhir());
                    ps.setString(4, kondisiAkhir);
                    ps.setInt(5, p.getHariTerlambat());
                    ps.setDouble(6, p.getTotalDenda());
                    ps.setString(7, statusBayar);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateBooking)) {
                    ps.setInt(1, p.getIdBooking());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateKendaraan)) {
                    ps.setInt(1, p.getKmAkhir());
                    ps.setString(2, kondisiAkhir);
                    ps.setInt(3, p.getIdKendaraan());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}