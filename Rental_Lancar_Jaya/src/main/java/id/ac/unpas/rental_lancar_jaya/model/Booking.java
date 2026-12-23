package id.ac.unpas.rental_lancar_jaya.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Booking {

    private int idBooking;
    private String kodeBooking;
    private int idPelanggan;
    private String namaPelanggan;
    private int idKendaraan;
    private String infoKendaraan;
    private int idPengguna;
    private LocalDate tanggalBooking;
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private int durasiHari;
    private double tarifPerHari;
    private double totalBiaya;
    private double uangMuka;
    private String statusBooking;
    private LocalDateTime createdAt;

    public Booking() {
    }

    public Booking(
            int idBooking,
            String kodeBooking,
            int idPelanggan,
            String namaPelanggan,
            int idKendaraan,
            String infoKendaraan,
            int idPengguna,
            LocalDate tanggalBooking,
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai,
            int durasiHari,
            double tarifPerHari,
            double totalBiaya,
            double uangMuka,
            String statusBooking,
            LocalDateTime createdAt) {
        this.idBooking = idBooking;
        this.kodeBooking = kodeBooking;
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.idKendaraan = idKendaraan;
        this.infoKendaraan = infoKendaraan;
        this.idPengguna = idPengguna;
        this.tanggalBooking = tanggalBooking;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.durasiHari = durasiHari;
        this.tarifPerHari = tarifPerHari;
        this.totalBiaya = totalBiaya;
        this.uangMuka = uangMuka;
        this.statusBooking = statusBooking;
        this.createdAt = createdAt;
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

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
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

    public String getInfoKendaraan() {
        return infoKendaraan;
    }

    public void setInfoKendaraan(String infoKendaraan) {
        this.infoKendaraan = infoKendaraan;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public LocalDate getTanggalBooking() {
        return tanggalBooking;
    }

    public void setTanggalBooking(LocalDate tanggalBooking) {
        this.tanggalBooking = tanggalBooking;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(LocalDate tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(LocalDate tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public int getDurasiHari() {
        return durasiHari;
    }

    public void setDurasiHari(int durasiHari) {
        this.durasiHari = durasiHari;
    }

    public double getTarifPerHari() {
        return tarifPerHari;
    }

    public void setTarifPerHari(double tarifPerHari) {
        this.tarifPerHari = tarifPerHari;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public double getUangMuka() {
        return uangMuka;
    }

    public void setUangMuka(double uangMuka) {
        this.uangMuka = uangMuka;
    }

    public String getStatusBooking() {
        return statusBooking;
    }

    public void setStatusBooking(String statusBooking) {
        this.statusBooking = statusBooking;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return kodeBooking + " - " + (namaPelanggan != null ? namaPelanggan : "");
    }
}