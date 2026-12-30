package id.ac.unpas.rental_lancar_jaya.view;

import id.ac.unpas.rental_lancar_jaya.dao.BookingDao;
import id.ac.unpas.rental_lancar_jaya.dao.PengembalianDao;
import id.ac.unpas.rental_lancar_jaya.dao.impl.BookingDaoImpl;
import id.ac.unpas.rental_lancar_jaya.dao.impl.PengembalianDaoImpl;
import id.ac.unpas.rental_lancar_jaya.model.Booking;
import id.ac.unpas.rental_lancar_jaya.model.Pengembalian;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PengembalianPanel extends JPanel {

    private final BookingDao bookingDao = new BookingDaoImpl();
    private final PengembalianDao pengembalianDao = new PengembalianDaoImpl();

    private final JComboBox<Booking> cmbBookingAktif = new JComboBox<>();
    private final JTextField txtTglKembali = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField txtKmAkhir = new JTextField("0", 10);
    private final JTextField txtDendaPerHari = new JTextField("50000", 12);
    private final JTextField txtHariTelat = new JTextField("0", 6);
    private final JTextField txtTotalDenda = new JTextField("0", 12);
    private final JComboBox<String> cmbStatusUnit = new JComboBox<>(new String[]{"TERSEDIA", "PERAWATAN"});
    private final JTextField txtCatatan = new JTextField(24);

    private final JButton btnHitung = new JButton("Hitung Denda");
    private final JButton btnSimpan = new JButton("Proses Pengembalian");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Kode Booking", "Pelanggan", "Kendaraan", "Tgl Kembali", "KM Akhir", "Telat (Hari)", "Total Denda", "Status Unit"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public PengembalianPanel() {
        setLayout(new BorderLayout(10, 10));
        txtHariTelat.setEditable(false);
        txtTotalDenda.setEditable(false);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        addRow(form, gbc, 0, "Booking Aktif", cmbBookingAktif, "Tgl Kembali (YYYY-MM-DD)", txtTglKembali);
        addRow(form, gbc, 1, "KM Akhir", txtKmAkhir, "Denda / Hari", txtDendaPerHari);
        addRow(form, gbc, 2, "Hari Terlambat", txtHariTelat, "Total Denda", txtTotalDenda);
        addRow(form, gbc, 3, "Status Unit Setelah Kembali", cmbStatusUnit, "Catatan", txtCatatan);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        actions.add(btnHitung);
        actions.add(btnSimpan);
        actions.add(btnRefresh);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        form.add(actions, gbc);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnHitung.addActionListener(e -> hitungDenda());
        btnSimpan.addActionListener(e -> simpanPengembalian());
        btnRefresh.addActionListener(e -> loadAll());

        loadAll();
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int row, String l1, Component c1, String l2, Component c2) {
        gbc.gridwidth = 1;
        gbc.gridy = row;
        gbc.gridx = 0;
        p.add(new JLabel(l1), gbc);
        gbc.gridx = 1;
        p.add(c1, gbc);
        gbc.gridx = 2;
        p.add(new JLabel(l2), gbc);
        gbc.gridx = 3;
        p.add(c2, gbc);
    }

    private Object invokeGetter(Object target, String... methodNames) {
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                return m.invoke(target);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        throw new IllegalStateException("Getter tidak ditemukan pada " + target.getClass().getSimpleName());
    }

    private int resolveIdBooking(Booking b) {
        Object val = invokeGetter(b, "getIdBooking", "getBookingId", "getId");
        return Integer.parseInt(String.valueOf(val));
    }

    private String resolveStatusBooking(Booking b) {
        Object val = invokeGetter(b, "getStatusBooking", "getStatus");
        return val == null ? "" : String.valueOf(val);
    }

    private int resolveIdKendaraan(Booking b) {
        Object val = invokeGetter(b, "getIdKendaraan", "getKendaraanId", "getId_kendaraan");
        return Integer.parseInt(String.valueOf(val));
    }

    private LocalDate resolveTglSelesai(Booking b) {
        Object rawDate = invokeGetter(b, "getTglSelesai", "getTanggalSelesai", "getTgl_selesai");
        if (rawDate == null) {
            throw new IllegalArgumentException("Tanggal selesai booking kosong.");
        }
        if (rawDate instanceof LocalDate ld) {
            return ld;
        }
        if (rawDate instanceof java.sql.Date sd) {
            return sd.toLocalDate();
        }
        if (rawDate instanceof java.util.Date ud) {
            return ud.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        String text = String.valueOf(rawDate).trim();
        if (text.length() >= 10) {
            text = text.substring(0, 10);
        }
        return LocalDate.parse(text);
    }

    private void loadAll() {
        try {
            cmbBookingAktif.removeAllItems();
            List<Booking> bookings = bookingDao.findAll();
            for (Booking b : bookings) {
                if ("AKTIF".equalsIgnoreCase(resolveStatusBooking(b))) {
                    cmbBookingAktif.addItem(b);
                }
            }

            model.setRowCount(0);
            for (Pengembalian pg : pengembalianDao.findAll()) {
                model.addRow(new Object[]{
                    pg.getIdPengembalian(),
                    pg.getKodeBooking(),
                    pg.getNamaPelanggan(),
                    pg.getPlatNomor() + " - " + pg.getMerkTipe(),
                    pg.getTglKembaliAktual(),
                    pg.getKmAkhir(),
                    pg.getHariTerlambat(),
                    pg.getTotalDenda(),
                    pg.getStatusUnit()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hitungDenda() {
        Booking b = (Booking) cmbBookingAktif.getSelectedItem();
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Pilih booking aktif terlebih dahulu.");
            return;
        }
        try {
            LocalDate tglKembali = LocalDate.parse(txtTglKembali.getText().trim());
            double dendaPerHari = Double.parseDouble(txtDendaPerHari.getText().trim());
            LocalDate tglSelesai = resolveTglSelesai(b);

            long selisih = ChronoUnit.DAYS.between(tglSelesai, tglKembali);
            int hariTelat = (int) Math.max(0, selisih);
            double total = hariTelat * Math.max(0, dendaPerHari);

            txtHariTelat.setText(String.valueOf(hariTelat));
            txtTotalDenda.setText(String.valueOf(total));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal/denda tidak valid: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanPengembalian() {
        Booking b = (Booking) cmbBookingAktif.getSelectedItem();
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Pilih booking aktif terlebih dahulu.");
            return;
        }
        hitungDenda();
        try {
            Pengembalian p = new Pengembalian();
            p.setIdBooking(resolveIdBooking(b));
            p.setIdKendaraan(resolveIdKendaraan(b));
            p.setTglKembaliAktual(LocalDate.parse(txtTglKembali.getText().trim()));
            p.setKmAkhir(Integer.parseInt(txtKmAkhir.getText().trim()));
            p.setHariTerlambat(Integer.parseInt(txtHariTelat.getText().trim()));
            p.setDendaPerHari(Double.parseDouble(txtDendaPerHari.getText().trim()));
            p.setTotalDenda(Double.parseDouble(txtTotalDenda.getText().trim()));
            p.setStatusUnit((String) cmbStatusUnit.getSelectedItem());
            p.setCatatan(txtCatatan.getText().trim());

            pengembalianDao.prosesPengembalian(p);
            JOptionPane.showMessageDialog(this, "Pengembalian berhasil diproses.");
            loadAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses pengembalian: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}