package id.ac.unpas.rental_lancar_jaya.model;

public class Kendaraan {

    private int idKendaraan;
    private int idJenis;
    private String namaJenis;
    private String platNomor;
    private String merek;
    private String model;
    private int tahun;
    private double tarifPerHari;
    private String status;

    public Kendaraan() {
    }

    public Kendaraan(
            int idKendaraan,
            int idJenis,
            String namaJenis,
            String platNomor,
            String merek,
            String model,
            int tahun,
            double tarifPerHari,
            String status) {
        this.idKendaraan = idKendaraan;
        this.idJenis = idJenis;
        this.namaJenis = namaJenis;
        this.platNomor = platNomor;
        this.merek = merek;
        this.model = model;
        this.tahun = tahun;
        this.tarifPerHari = tarifPerHari;
        this.status = status;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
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

    public String getPlatNomor() {
        return platNomor;
    }

    public void setPlatNomor(String platNomor) {
        this.platNomor = platNomor;
    }

    public String getMerek() {
        return merek;
    }

    public void setMerek(String merek) {
        this.merek = merek;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    public double getTarifPerHari() {
        return tarifPerHari;
    }

    public void setTarifPerHari(double tarifPerHari) {
        this.tarifPerHari = tarifPerHari;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return platNomor + " - " + merek + " " + model;
    }
}