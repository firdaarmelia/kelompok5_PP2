package id.ac.unpas.rental_lancar_jaya.dao.impl;

import id.ac.unpas.rental_lancar_jaya.dao.PelangganDao;
import id.ac.unpas.rental_lancar_jaya.model.Pelanggan;
import id.ac.unpas.rental_lancar_jaya.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PelangganDaoImpl implements PelangganDao {

    private static final String BASE_SELECT =
            "SELECT id_pelanggan, nik, nama_lengkap, no_hp, alamat, no_sim FROM pelanggan ";

    @Override
    public List<Pelanggan> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY nama_lengkap ASC";
        List<Pelanggan> list = new ArrayList<>();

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
    public Pelanggan findById(int idPelanggan) throws SQLException {
        String sql = BASE_SELECT + "WHERE id_pelanggan = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public int insert(Pelanggan pelanggan) throws SQLException {
        String sql = "INSERT INTO pelanggan (nik, nama_lengkap, no_hp, alamat, no_sim) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, pelanggan.getNik());
            ps.setString(2, pelanggan.getNamaLengkap());
            ps.setString(3, pelanggan.getNoHp());
            ps.setString(4, pelanggan.getAlamat());
            ps.setString(5, pelanggan.getNoSim());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                return -1;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    pelanggan.setIdPelanggan(id);
                    return id;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean update(Pelanggan pelanggan) throws SQLException {
        String sql = "UPDATE pelanggan SET nik = ?, nama_lengkap = ?, no_hp = ?, alamat = ?, no_sim = ? "
                + "WHERE id_pelanggan = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pelanggan.getNik());
            ps.setString(2, pelanggan.getNamaLengkap());
            ps.setString(3, pelanggan.getNoHp());
            ps.setString(4, pelanggan.getAlamat());
            ps.setString(5, pelanggan.getNoSim());
            ps.setInt(6, pelanggan.getIdPelanggan());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idPelanggan) throws SQLException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPelanggan);
            return ps.executeUpdate() > 0;
        }
    }

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        Pelanggan p = new Pelanggan();
        p.setIdPelanggan(rs.getInt("id_pelanggan"));
        p.setNik(rs.getString("nik"));
        p.setNamaLengkap(rs.getString("nama_lengkap"));
        p.setNoHp(rs.getString("no_hp"));
        p.setAlamat(rs.getString("alamat"));
        p.setNoSim(rs.getString("no_sim"));
        return p;
    }
}