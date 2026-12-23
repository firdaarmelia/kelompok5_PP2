package id.ac.unpas.rental_lancar_jaya.dao.impl;

import id.ac.unpas.rental_lancar_jaya.dao.JenisKendaraanDao;
import id.ac.unpas.rental_lancar_jaya.model.JenisKendaraan;
import id.ac.unpas.rental_lancar_jaya.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JenisKendaraanDaoImpl implements JenisKendaraanDao {

    @Override
    public List<JenisKendaraan> findAll() throws SQLException {
        String sql = "SELECT id_jenis, nama_jenis, denda_per_hari FROM jenis_kendaraan ORDER BY nama_jenis ASC";
        List<JenisKendaraan> list = new ArrayList<>();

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
    public JenisKendaraan findById(int idJenis) throws SQLException {
        String sql = "SELECT id_jenis, nama_jenis, denda_per_hari FROM jenis_kendaraan WHERE id_jenis = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idJenis);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public int insert(JenisKendaraan jenis) throws SQLException {
        String sql = "INSERT INTO jenis_kendaraan (nama_jenis, denda_per_hari) VALUES (?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, jenis.getNamaJenis());
            ps.setDouble(2, jenis.getDendaPerHari());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    jenis.setIdJenis(id);
                    return id;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean update(JenisKendaraan jenis) throws SQLException {
        String sql = "UPDATE jenis_kendaraan SET nama_jenis = ?, denda_per_hari = ? WHERE id_jenis = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, jenis.getNamaJenis());
            ps.setDouble(2, jenis.getDendaPerHari());
            ps.setInt(3, jenis.getIdJenis());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idJenis) throws SQLException {
        String sql = "DELETE FROM jenis_kendaraan WHERE id_jenis = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idJenis);
            return ps.executeUpdate() > 0;
        }
    }

    private JenisKendaraan mapRow(ResultSet rs) throws SQLException {
        JenisKendaraan jenis = new JenisKendaraan();
        jenis.setIdJenis(rs.getInt("id_jenis"));
        jenis.setNamaJenis(rs.getString("nama_jenis"));
        jenis.setDendaPerHari(rs.getDouble("denda_per_hari"));
        return jenis;
    }
}