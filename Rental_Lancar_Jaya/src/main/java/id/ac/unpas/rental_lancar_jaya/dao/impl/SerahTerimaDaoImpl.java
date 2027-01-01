package id.ac.unpas.rental_lancar_jaya.dao.impl;

import id.ac.unpas.rental_lancar_jaya.dao.SerahTerimaDao;
import id.ac.unpas.rental_lancar_jaya.model.SerahTerima;
import id.ac.unpas.rental_lancar_jaya.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SerahTerimaDaoImpl implements SerahTerimaDao {

    @Override
    public List<SerahTerima> findAll() throws SQLException {
        String sql = """
            SELECT id_serah, id_booking, tgl_serah, km_awal, kondisi_awal
            FROM serah_terima
            ORDER BY id_serah DESC
            """;

        List<SerahTerima> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SerahTerima s = new SerahTerima();
                s.setIdSerah(rs.getInt("id_serah"));
                s.setIdBooking(rs.getInt("id_booking"));
                Date tgl = rs.getDate("tgl_serah");
                if (tgl != null) {
                    s.setTglSerah(tgl.toLocalDate());
                }
                s.setKmAwal(rs.getInt("km_awal"));
                s.setKondisiAwal(rs.getString("kondisi_awal"));
                list.add(s);
            }
        }
        return list;
    }

    @Override
    public void simpan(SerahTerima s) throws SQLException {
        String sql = """
            INSERT INTO serah_terima (id_booking, tgl_serah, km_awal, kondisi_awal)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getIdBooking());
            ps.setDate(2, Date.valueOf(s.getTglSerah()));
            ps.setInt(3, s.getKmAwal());
            ps.setString(4, s.getKondisiAwal());
            ps.executeUpdate();
        }
    }
}