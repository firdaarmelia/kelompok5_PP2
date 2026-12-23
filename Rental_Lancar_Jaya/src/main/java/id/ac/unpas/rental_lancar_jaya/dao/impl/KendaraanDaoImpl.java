package id.ac.unpas.rental_lancar_jaya.dao.impl;

import id.ac.unpas.rental_lancar_jaya.dao.KendaraanDao;
import id.ac.unpas.rental_lancar_jaya.model.Kendaraan;
import id.ac.unpas.rental_lancar_jaya.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KendaraanDaoImpl implements KendaraanDao {

    private static final String BASE_SELECT =
            "SELECT k.id_kendaraan, k.id_jenis, j.nama_jenis, k.plat_nomor, "
            + "k.merek, k.model, k.tahun, k.tarif_per_hari, k.status "
            + "FROM kendaraan k "
            + "LEFT JOIN jenis_kendaraan j ON k.id_jenis = j.id_jenis ";

    @Override
    public List<Kendaraan> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY k.id_kendaraan DESC";
        List<Kendaraan> list = new ArrayList<>();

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
    public List<Kendaraan> findTersedia() throws SQLException {
        String sql = BASE_SELECT + "WHERE k.status = 'TERSEDIA' ORDER BY k.plat_nomor ASC";
        List<Kendaraan> list = new ArrayList<>();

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
    public Kendaraan findById(int idKendaraan) throws SQLException {
        String sql = BASE_SELECT + "WHERE k.id_kendaraan = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKendaraan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public int insert(Kendaraan kendaraan) throws SQLException {
        String sql = "INSERT INTO kendaraan (id_jenis, plat_nomor, merek, model, tahun, tarif_per_hari, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, kendaraan.getIdJenis());
            ps.setString(2, kendaraan.getPlatNomor());
            ps.setString(3, kendaraan.getMerek());
            ps.setString(4, kendaraan.getModel());
            ps.setInt(5, kendaraan.getTahun());
            ps.setDouble(6, kendaraan.getTarifPerHari());
            ps.setString(7, kendaraan.getStatus());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    kendaraan.setIdKendaraan(id);
                    return id;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean update(Kendaraan kendaraan) throws SQLException {
        String sql = "UPDATE kendaraan SET id_jenis = ?, plat_nomor = ?, merek = ?, model = ?, "
                + "tahun = ?, tarif_per_hari = ?, status = ? WHERE id_kendaraan = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, kendaraan.getIdJenis());
            ps.setString(2, kendaraan.getPlatNomor());
            ps.setString(3, kendaraan.getMerek());
            ps.setString(4, kendaraan.getModel());
            ps.setInt(5, kendaraan.getTahun());
            ps.setDouble(6, kendaraan.getTarifPerHari());
            ps.setString(7, kendaraan.getStatus());
            ps.setInt(8, kendaraan.getIdKendaraan());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateStatus(int idKendaraan, String status) throws SQLException {
        String sql = "UPDATE kendaraan SET status = ? WHERE id_kendaraan = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, idKendaraan);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idKendaraan) throws SQLException {
        String sql = "DELETE FROM kendaraan WHERE id_kendaraan = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKendaraan);
            return ps.executeUpdate() > 0;
        }
    }

    private Kendaraan mapRow(ResultSet rs) throws SQLException {
        Kendaraan k = new Kendaraan();
        k.setIdKendaraan(rs.getInt("id_kendaraan"));
        k.setIdJenis(rs.getInt("id_jenis"));
        k.setNamaJenis(rs.getString("nama_jenis"));
        k.setPlatNomor(rs.getString("plat_nomor"));
        k.setMerek(rs.getString("merek"));
        k.setModel(rs.getString("model"));
        k.setTahun(rs.getInt("tahun"));
        k.setTarifPerHari(rs.getDouble("tarif_per_hari"));
        k.setStatus(rs.getString("status"));
        return k;
    }
}