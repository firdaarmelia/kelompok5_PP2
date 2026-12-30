package id.ac.unpas.rental_lancar_jaya.model;

import java.time.LocalDate;

public class Pengembalian {

    private int idPengembalian;
    private int idBooking;
    private String kodeBooking;
    private String namaPelanggan;
    private int idKendaraan;
    private String platNomor;
    private String merkTipe;
    private LocalDate tglSelesaiBooking;
    private LocalDate tglKembaliAktual;
    private int kmAkhir;
    private int hariTerlambat;
    private double dendaPerHari;
    private double totalDenda;
    private String statusUnit;
    private String catatan;

    public int getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(int idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public int getIdBooking() {
        return idBooking;
    }

    public void setIdBooking(int idBooking) {
        this.idBooking = idBooking;
    }

    public String getKodeBooking() {
        return kodeBooking;
    }

    public void setKodeBooking(String kodeBooking) {
        this.kodeBooking = kodeBooking;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public void setPlatNomor(String platNomor) {
        this.platNomor = platNomor;
    }

    public String getMerkTipe() {
        return merkTipe;
    }

    public void setMerkTipe(String merkTipe) {
        this.merkTipe = merkTipe;
    }

    public LocalDate getTglSelesaiBooking() {
        return tglSelesaiBooking;
    }

    public void setTglSelesaiBooking(LocalDate tglSelesaiBooking) {
        this.tglSelesaiBooking = tglSelesaiBooking;
    }

    public LocalDate getTglKembaliAktual() {
        return tglKembaliAktual;
    }

    public void setTglKembaliAktual(LocalDate tglKembaliAktual) {
        this.tglKembaliAktual = tglKembaliAktual;
    }

    public int getKmAkhir() {
        return kmAkhir;
    }

    public void setKmAkhir(int kmAkhir) {
        this.kmAkhir = kmAkhir;
    }

    public int getHariTerlambat() {
        return hariTerlambat;
    }

    public void setHariTerlambat(int hariTerlambat) {
        this.hariTerlambat = hariTerlambat;
    }

    public double getDendaPerHari() {
        return dendaPerHari;
    }

    public void setDendaPerHari(double dendaPerHari) {
        this.dendaPerHari = dendaPerHari;
    }

    public double getTotalDenda() {
        return totalDenda;
    }

    public void setTotalDenda(double totalDenda) {
        this.totalDenda = totalDenda;
    }

    public String getStatusUnit() {
        return statusUnit;
    }

    public void setStatusUnit(String statusUnit) {
        this.statusUnit = statusUnit;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}