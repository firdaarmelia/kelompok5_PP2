package id.ac.unpas.rental_lancar_jaya.view;

import id.ac.unpas.rental_lancar_jaya.dao.BookingDao;
import id.ac.unpas.rental_lancar_jaya.dao.KendaraanDao;
import id.ac.unpas.rental_lancar_jaya.dao.PelangganDao;
import id.ac.unpas.rental_lancar_jaya.dao.impl.BookingDaoImpl;
import id.ac.unpas.rental_lancar_jaya.dao.impl.KendaraanDaoImpl;
import id.ac.unpas.rental_lancar_jaya.dao.impl.PelangganDaoImpl;
import id.ac.unpas.rental_lancar_jaya.model.Booking;
import id.ac.unpas.rental_lancar_jaya.model.Kendaraan;
import id.ac.unpas.rental_lancar_jaya.model.Pelanggan;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class BookingPanel extends JPanel {

    private final BookingDao bookingDao = new BookingDaoImpl();
    private final PelangganDao pelangganDao = new PelangganDaoImpl();
    private final KendaraanDao kendaraanDao = new KendaraanDaoImpl();

    private final int idPenggunaAktif;

    private final JTextField txtKodeBooking = new JTextField(16);
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Kendaraan> cmbKendaraan = new JComboBox<>();
    private final JTextField txtTanggalMulai = new JTextField(12);
    private final JTextField txtTanggalSelesai = new JTextField(12);
    private final JTextField txtDurasi = new JTextField(6);
    private final JTextField txtTotalBiaya = new JTextField(14);
    private final JTextField txtUangMuka = new JTextField(14);

    private final JButton btnHitung = new JButton("Hitung Biaya");
    private final JButton btnSimpan = new JButton("Simpan Booking");
    private final JButton btnBatalkan = new JButton("Batalkan Booking");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{
                "ID", "Kode", "Pelanggan", "Kendaraan", "Mulai", "Selesai",
                "Durasi", "Total", "DP", "Status"
            }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private List<Booking> currentList;

    public BookingPanel() {
        this(1);
    }

    public BookingPanel(int idPenggunaAktif) {
        this.idPenggunaAktif = idPenggunaAktif;
        initComponents();
        loadCombos();
        resetForm();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        txtDurasi.setEditable(false);
        txtTotalBiaya.setEditable(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 6);
        gbc.anchor = GridBagConstraints.WEST;

        addRow(formPanel, gbc, 0, "Kode Booking", txtKodeBooking, "Pelanggan", cmbPelanggan);
        addRow(formPanel, gbc, 1, "Kendaraan Tersedia", cmbKendaraan, "Tgl Mulai (YYYY-MM-DD)", txtTanggalMulai);
        addRow(formPanel, gbc, 2, "Tgl Selesai (YYYY-MM-DD)", txtTanggalSelesai, "Durasi (Hari)", txtDurasi);
        addRow(formPanel, gbc, 3, "Total Biaya", txtTotalBiaya, "Uang Muka (DP)", txtUangMuka);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        buttonPanel.add(btnHitung);
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnBatalkan);
        buttonPanel.add(btnReset);
        buttonPanel.add(btnRefresh);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnHitung.addActionListener(e -> hitungBiaya());
        cmbKendaraan.addActionListener(e -> hitungBiayaSilently());
        btnSimpan.addActionListener(e -> simpanBooking());
        btnBatalkan.addActionListener(e -> batalkanBooking());
        btnReset.addActionListener(e -> resetForm());
        btnRefresh.addActionListener(e -> {
            loadCombos();
            loadData();
        });
    }

    private void addRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label1,
            java.awt.Component comp1,
            String label2,
            java.awt.Component comp2) {
        gbc.gridwidth = 1;
        gbc.gridy = row;

        gbc.gridx = 0;
        panel.add(new JLabel(label1), gbc);
        gbc.gridx = 1;
        panel.add(comp1, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel(label2), gbc);
        gbc.gridx = 3;
        panel.add(comp2, gbc);
    }

    private void loadCombos() {
        try {
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganDao.findAll()) {
                cmbPelanggan.addItem(p);
            }

            cmbKendaraan.removeAllItems();
            for (Kendaraan k : kendaraanDao.findTersedia()) {
                cmbKendaraan.addItem(k);
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data pelanggan/kendaraan: " + ex.getMessage());
        }
    }

    private void loadData() {
        try {
            currentList = bookingDao.findAll();
            tableModel.setRowCount(0);
            for (Booking b : currentList) {
                tableModel.addRow(new Object[]{
                    b.getIdBooking(),
                    b.getKodeBooking(),
                    b.getNamaPelanggan(),
                    b.getInfoKendaraan(),
                    b.getTanggalMulai(),
                    b.getTanggalSelesai(),
                    b.getDurasiHari(),
                    b.getTotalBiaya(),
                    b.getUangMuka(),
                    b.getStatusBooking()
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data booking: " + ex.getMessage());
        }
    }

    private void hitungBiayaSilently() {
        try {
            hitungBiayaInternal(false);
        } catch (IllegalArgumentException ignored) {
            // Abaikan saat input tanggal belum lengkap
        }
    }

    private void hitungBiaya() {
        try {
            hitungBiayaInternal(true);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private int hitungBiayaInternal(boolean strict) {
        Kendaraan k = (Kendaraan) cmbKendaraan.getSelectedItem();
        if (k == null) {
            if (strict) {
                throw new IllegalArgumentException("Tidak ada kendaraan tersedia.");
            }
            return 0;
        }

        LocalDate mulai;
        LocalDate selesai;
        try {
            mulai = LocalDate.parse(txtTanggalMulai.getText().trim());
            selesai = LocalDate.parse(txtTanggalSelesai.getText().trim());
        } catch (DateTimeParseException ex) {
            if (strict) {
                throw new IllegalArgumentException("Format tanggal harus YYYY-MM-DD.");
            }
            return 0;
        }

        long days = ChronoUnit.DAYS.between(mulai, selesai);
        if (days <= 0) {
            if (strict) {
                throw new IllegalArgumentException("Tanggal selesai harus setelah tanggal mulai.");
            }
            return 0;
        }

        int durasi = (int) days;
        double total = durasi * k.getTarifPerHari();
        txtDurasi.setText(String.valueOf(durasi));
        txtTotalBiaya.setText(String.valueOf(total));
        return durasi;
    }

    private void simpanBooking() {
        Pelanggan pelanggan = (Pelanggan) cmbPelanggan.getSelectedItem();
        Kendaraan kendaraan = (Kendaraan) cmbKendaraan.getSelectedItem();
        String kode = txtKodeBooking.getText().trim();

        if (kode.isEmpty()) {
            showError("Kode booking wajib diisi.");
            return;
        }
        if (pelanggan == null || kendaraan == null) {
            showError("Pilih pelanggan dan kendaraan tersedia terlebih dahulu.");
            return;
        }

        int durasi;
        try {
            durasi = hitungBiayaInternal(true);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }

        double uangMuka;
        try {
            String dpText = txtUangMuka.getText().trim();
            uangMuka = dpText.isEmpty() ? 0.0 : Double.parseDouble(dpText);
            if (uangMuka < 0) {
                showError("Uang muka tidak boleh negatif.");
                return;
            }
        } catch (NumberFormatException ex) {
            showError("Format uang muka harus berupa angka.");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate mulai = LocalDate.parse(txtTanggalMulai.getText().trim());
        LocalDate selesai = LocalDate.parse(txtTanggalSelesai.getText().trim());
        double totalBiaya = durasi * kendaraan.getTarifPerHari();

        Booking booking = new Booking();
        booking.setKodeBooking(kode);
        booking.setIdPelanggan(pelanggan.getIdPelanggan());
        booking.setIdKendaraan(kendaraan.getIdKendaraan());
        booking.setIdPengguna(idPenggunaAktif);
        booking.setTanggalBooking(today);
        booking.setTanggalMulai(mulai);
        booking.setTanggalSelesai(selesai);
        booking.setDurasiHari(durasi);
        booking.setTarifPerHari(kendaraan.getTarifPerHari());
        booking.setTotalBiaya(totalBiaya);
        booking.setUangMuka(uangMuka);
        booking.setStatusBooking("BOOKED");

        try {
            bookingDao.insert(booking);
            kendaraanDao.updateStatus(kendaraan.getIdKendaraan(), "DISEWA");
            JOptionPane.showMessageDialog(this, "Booking berhasil disimpan.");
            loadCombos();
            resetForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal menyimpan booking: " + ex.getMessage());
        }
    }

    private void batalkanBooking() {
        int row = table.getSelectedRow();
        if (row < 0 || currentList == null || row >= currentList.size()) {
            showError("Pilih baris booking yang ingin dibatalkan.");
            return;
        }
        Booking b = currentList.get(row);
        if ("DIBATALKAN".equalsIgnoreCase(b.getStatusBooking())) {
            showError("Booking ini sudah dibatalkan.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Batalkan booking " + b.getKodeBooking() + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (bookingDao.updateStatus(b.getIdBooking(), "DIBATALKAN")) {
                if ("BOOKED".equalsIgnoreCase(b.getStatusBooking())) {
                    kendaraanDao.updateStatus(b.getIdKendaraan(), "TERSEDIA");
                }
                JOptionPane.showMessageDialog(this, "Booking dibatalkan.");
                loadCombos();
                loadData();
            }
        } catch (SQLException ex) {
            showError("Gagal membatalkan booking: " + ex.getMessage());
        }
    }

    private void resetForm() {
        txtKodeBooking.setText("BK-" + System.currentTimeMillis() % 100000);
        LocalDate today = LocalDate.now();
        txtTanggalMulai.setText(today.toString());
        txtTanggalSelesai.setText(today.plusDays(1).toString());
        txtUangMuka.setText("0");
        hitungBiayaSilently();
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}