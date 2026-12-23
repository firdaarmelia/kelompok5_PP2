package id.ac.unpas.rental_lancar_jaya.dao.impl;

import id.ac.unpas.rental_lancar_jaya.dao.PenggunaDao;
import id.ac.unpas.rental_lancar_jaya.model.Pengguna;
import id.ac.unpas.rental_lancar_jaya.util.DatabaseUtil;
import id.ac.unpas.rental_lancar_jaya.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PenggunaDaoImpl implements PenggunaDao {

    @Override
    public Optional<Pengguna> authenticate(String username, String plainPassword) {
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, role, aktif "
                   + "FROM pengguna WHERE username = ? AND aktif = 1";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        Pengguna p = new Pengguna();
                        p.setIdPengguna(rs.getInt("id_pengguna"));
                        p.setUsername(rs.getString("username"));
                        p.setPasswordHash(storedHash);
                        p.setNamaLengkap(rs.getString("nama_lengkap"));
                        p.setRole(rs.getString("role"));
                        p.setAktif(rs.getBoolean("aktif"));
                        return Optional.of(p);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal autentikasi pengguna", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Pengguna> findAll() {
        List<Pengguna> list = new ArrayList<>();
        String sql = "SELECT id_pengguna, username, nama_lengkap, role, aktif FROM pengguna ORDER BY id_pengguna";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pengguna p = new Pengguna();
                p.setIdPengguna(rs.getInt("id_pengguna"));
                p.setUsername(rs.getString("username"));
                p.setNamaLengkap(rs.getString("nama_lengkap"));
                p.setRole(rs.getString("role"));
                p.setAktif(rs.getBoolean("aktif"));
                list.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat data pengguna", e);
        }
        return list;
    }

    @Override
    public boolean insert(Pengguna pengguna, String plainPassword) {
        String sql = "INSERT INTO pengguna (username, password_hash, nama_lengkap, role, aktif) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pengguna.getUsername());
            ps.setString(2, PasswordUtil.hashPassword(plainPassword));
            ps.setString(3, pengguna.getNamaLengkap());
            ps.setString(4, pengguna.getRole());
            ps.setBoolean(5, pengguna.isAktif());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah pengguna", e);
        }
    }

    @Override
    public boolean updateStatusAktif(int idPengguna, boolean aktif) {
        String sql = "UPDATE pengguna SET aktif = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, idPengguna);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah status pengguna", e);
        }
    }
}