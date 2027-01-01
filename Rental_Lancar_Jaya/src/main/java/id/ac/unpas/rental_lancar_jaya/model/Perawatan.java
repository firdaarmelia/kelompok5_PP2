package id.ac.unpas.rental_lancar_jaya.model;

import java.time.LocalDate;

public class Perawatan {

    private int idPerawatan;
    private int idKendaraan;
    private LocalDate tglMulai;
    private LocalDate tglSelesai;
    private String deskripsi;
    private double biaya;
    private String statusServis;

    public int getIdPerawatan() { return idPerawatan; }
    public void setIdPerawatan(int idPerawatan) { this.idPerawatan = idPerawatan; }

    public int getIdKendaraan() { return idKendaraan; }
    public void setIdKendaraan(int idKendaraan) { this.idKendaraan = idKendaraan; }

    public LocalDate getTglMulai() { return tglMulai; }
    public void setTglMulai(LocalDate tglMulai) { this.tglMulai = tglMulai; }

    public LocalDate getTglSelesai() { return tglSelesai; }
    public void setTglSelesai(LocalDate tglSelesai) { this.tglSelesai = tglSelesai; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public double getBiaya() { return biaya; }
    public void setBiaya(double biaya) { this.biaya = biaya; }

    public String getStatusServis() { return statusServis; }
    public void setStatusServis(String statusServis) { this.statusServis = statusServis; }
}