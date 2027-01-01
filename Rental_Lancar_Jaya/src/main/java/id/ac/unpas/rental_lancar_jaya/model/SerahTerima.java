package id.ac.unpas.rental_lancar_jaya.model;

import java.time.LocalDate;

public class SerahTerima {

    private int idSerah;
    private int idBooking;
    private LocalDate tglSerah;
    private int kmAwal;
    private String kondisiAwal;

    public int getIdSerah() { return idSerah; }
    public void setIdSerah(int idSerah) { this.idSerah = idSerah; }

    public int getIdBooking() { return idBooking; }
    public void setIdBooking(int idBooking) { this.idBooking = idBooking; }

    public LocalDate getTglSerah() { return tglSerah; }
    public void setTglSerah(LocalDate tglSerah) { this.tglSerah = tglSerah; }

    public int getKmAwal() { return kmAwal; }
    public void setKmAwal(int kmAwal) { this.kmAwal = kmAwal; }

    public String getKondisiAwal() { return kondisiAwal; }
    public void setKondisiAwal(String kondisiAwal) { this.kondisiAwal = kondisiAwal; }
}