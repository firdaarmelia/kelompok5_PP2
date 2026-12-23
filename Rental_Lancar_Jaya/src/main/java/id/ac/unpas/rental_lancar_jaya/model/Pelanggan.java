package id.ac.unpas.rental_lancar_jaya.model;

public class Pelanggan {

    private int idPelanggan;
    private String nik;
    private String namaLengkap;
    private String noHp;
    private String alamat;
    private String noSim;

    public Pelanggan() {
    }

    public Pelanggan(
            int idPelanggan,
            String nik,
            String namaLengkap,
            String noHp,
            String alamat,
            String noSim) {
        this.idPelanggan = idPelanggan;
        this.nik = nik;
        this.namaLengkap = namaLengkap;
        this.noHp = noHp;
        this.alamat = alamat;
        this.noSim = noSim;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoSim() {
        return noSim;
    }

    public void setNoSim(String noSim) {
        this.noSim = noSim;
    }

    @Override
    public String toString() {
        return nik + " - " + namaLengkap;
    }
}