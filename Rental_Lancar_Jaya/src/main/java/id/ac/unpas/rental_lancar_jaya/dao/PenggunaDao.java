package id.ac.unpas.rental_lancar_jaya.dao;

import id.ac.unpas.rental_lancar_jaya.model.Pengguna;
import java.util.List;
import java.util.Optional;

public interface PenggunaDao {
    Optional<Pengguna> authenticate(String username, String plainPassword);
    List<Pengguna> findAll();
    boolean insert(Pengguna pengguna, String plainPassword);
    boolean updateStatusAktif(int idPengguna, boolean aktif);
}