package id.ac.unpas.rental_lancar_jaya.model;

public class JenisKendaraan {

    private int idJenis;
    private String namaJenis;
    private double dendaPerHari;

    public JenisKendaraan() {
    }

    public JenisKendaraan(int idJenis, String namaJenis, double dendaPerHari) {
        this.idJenis = idJenis;
        this.namaJenis = namaJenis;
        this.dendaPerHari = dendaPerHari;
    }

    public int getIdJenis() {
        return idJenis;
    }

    public void setIdJenis(int idJenis) {
        this.idJenis = idJenis;
    }

    public String getNamaJenis() {
        return namaJenis;
    }

    public void setNamaJenis(String namaJenis) {
        this.namaJenis = namaJenis;
    }

    public double getDendaPerHari() {
        return dendaPerHari;
    }

    public void setDendaPerHari(double dendaPerHari) {
        this.dendaPerHari = dendaPerHari;
    }

    @Override
    public String toString() {
        return namaJenis;
    }
}