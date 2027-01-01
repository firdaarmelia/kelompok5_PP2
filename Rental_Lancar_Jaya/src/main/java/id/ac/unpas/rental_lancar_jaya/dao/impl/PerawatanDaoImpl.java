package id.ac.unpas.rental_lancar_jaya.dao.impl;

import id.ac.unpas.rental_lancar_jaya.dao.PerawatanDao;
import id.ac.unpas.rental_lancar_jaya.model.Perawatan;
import id.ac.unpas.rental_lancar_jaya.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PerawatanDaoImpl implements PerawatanDao {

    @Override
    public List<Perawatan> findAll() throws SQLException {
        String sql = """
            SELECT id_perawatan, id_kendaraan, tgl_mulai, tgl_selesai,
                   deskripsi, biaya, status_servis
            FROM perawatan
            ORDER BY id_perawatan DESC
            """;

        List<Perawatan> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Perawatan p = new Perawatan();
                p.setIdPerawatan(rs.getInt("id_perawatan"));
                p.setIdKendaraan(rs.getInt("id_kendaraan"));
                Date tglMulai = rs.getDate("tgl_mulai");
                Date tglSelesai = rs.getDate("tgl_selesai");
                if (tglMulai != null) p.setTglMulai(tglMulai.toLocalDate());
                if (tglSelesai != null) p.setTglSelesai(tglSelesai.toLocalDate());
                p.setDeskripsi(rs.getString("deskripsi"));
                p.setBiaya(rs.getDouble("biaya"));
                p.setStatusServis(rs.getString("status_servis"));
                list.add(p);
            }
        }
        return list;
    }

    @Override
    public void simpan(Perawatan p) throws SQLException {
        String sqlInsert = """
            INSERT INTO perawatan (id_kendaraan, tgl_mulai, tgl_selesai, deskripsi, biaya, status_servis)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        String sqlUpdateKendaraan = "UPDATE kendaraan SET status = 'PERAWATAN' WHERE id_kendaraan = ?";

        String statusServis = (p.getStatusServis() == null || p.getStatusServis().isBlank())
                ? "BERJALAN" : p.getStatusServis().trim();

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, p.getIdKendaraan());
                    ps.setDate(2, Date.valueOf(p.getTglMulai()));
                    if (p.getTglSelesai() != null) {
                        ps.setDate(3, Date.valueOf(p.getTglSelesai()));
                    } else {
                        ps.setNull(3, Types.DATE);
                    }
                    ps.setString(4, p.getDeskripsi());
                    ps.setDouble(5, p.getBiaya());
                    ps.setString(6, statusServis);
                    ps.executeUpdate();
                }
                if ("BERJALAN".equalsIgnoreCase(statusServis)) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlUpdateKendaraan)) {
                        ps.setInt(1, p.getIdKendaraan());
                        ps.executeUpdate();
                    }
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

    @Override
    public void selesaikan(int idPerawatan, int idKendaraan, LocalDate tglSelesai, String statusKendaraanBaru) throws SQLException {
        String sqlUpdatePerawatan = "UPDATE perawatan SET tgl_selesai = ?, status_servis = 'SELESAI' WHERE id_perawatan = ?";
        String sqlUpdateKendaraan = "UPDATE kendaraan SET status = ? WHERE id_kendaraan = ?";

        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdatePerawatan)) {
                    ps.setDate(1, Date.valueOf(tglSelesai));
                    ps.setInt(2, idPerawatan);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateKendaraan)) {
                    ps.setString(1, statusKendaraanBaru);
                    ps.setInt(2, idKendaraan);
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