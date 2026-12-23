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
        if (username == null || username.isBlank() || plainPassword == null || plainPassword.isEmpty()) {
            return Optional.empty();
        }

        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, peran "
                   + "FROM pengguna WHERE username = ? LIMIT 1";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                String storedHash = rs.getString("password_hash");
                if (storedHash == null || storedHash.isBlank()) {
                    return Optional.empty();
                }

                if (!PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                    return Optional.empty();
                }

                Pengguna pengguna = new Pengguna();
                pengguna.setIdPengguna(rs.getInt("id_pengguna"));
                pengguna.setUsername(rs.getString("username"));
                pengguna.setNamaLengkap(rs.getString("nama_lengkap"));
                pengguna.setRole(rs.getString("peran"));
                return Optional.of(pengguna);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal autentikasi pengguna: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pengguna> findAll() {
        String sql = "SELECT id_pengguna, username, nama_lengkap, peran "
                   + "FROM pengguna ORDER BY id_pengguna ASC";
        List<Pengguna> list = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pengguna pengguna = new Pengguna();
                pengguna.setIdPengguna(rs.getInt("id_pengguna"));
                pengguna.setUsername(rs.getString("username"));
                pengguna.setNamaLengkap(rs.getString("nama_lengkap"));
                pengguna.setRole(rs.getString("peran"));
                list.add(pengguna);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar pengguna: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean insert(Pengguna pengguna, String plainPassword) {
        if (pengguna == null || plainPassword == null || plainPassword.isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO pengguna (username, password_hash, nama_lengkap, peran) "
                   + "VALUES (?, ?, ?, ?)";
        String hash = PasswordUtil.hashPassword(plainPassword);

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pengguna.getUsername().trim());
            ps.setString(2, hash);
            ps.setString(3, pengguna.getNamaLengkap().trim());
            ps.setString(4, pengguna.getRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah pengguna: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateStatusAktif(int idPengguna, boolean aktif) {
        // Skema tabel pengguna belum punya kolom aktif/status; pertahankan kompatibilitas kontrak DAO.
        return idPengguna > 0 && aktif;
    }
}