package id.ac.unpas.rental_lancar_jaya.view;

import id.ac.unpas.rental_lancar_jaya.dao.JenisKendaraanDao;
import id.ac.unpas.rental_lancar_jaya.dao.KendaraanDao;
import id.ac.unpas.rental_lancar_jaya.dao.impl.JenisKendaraanDaoImpl;
import id.ac.unpas.rental_lancar_jaya.dao.impl.KendaraanDaoImpl;
import id.ac.unpas.rental_lancar_jaya.model.JenisKendaraan;
import id.ac.unpas.rental_lancar_jaya.model.Kendaraan;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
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

public class KendaraanPanel extends JPanel {

    private final KendaraanDao kendaraanDao = new KendaraanDaoImpl();
    private final JenisKendaraanDao jenisDao = new JenisKendaraanDaoImpl();

    private final JTextField txtId = new JTextField(8);
    private final JComboBox<JenisKendaraan> cmbJenis = new JComboBox<>();
    private final JTextField txtPlatNomor = new JTextField(14);
    private final JTextField txtMerek = new JTextField(16);
    private final JTextField txtModel = new JTextField(16);
    private final JTextField txtTahun = new JTextField(8);
    private final JTextField txtTarifPerHari = new JTextField(14);
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[]{"TERSEDIA", "DISEWA", "PERAWATAN"});

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Jenis", "Plat Nomor", "Merek", "Model", "Tahun", "Tarif / Hari", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private List<Kendaraan> currentList;

    public KendaraanPanel() {
        initComponents();
        loadJenisCombo();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        txtId.setEditable(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 6);
        gbc.anchor = GridBagConstraints.WEST;

        addRow(formPanel, gbc, 0, "ID", txtId, "Plat Nomor", txtPlatNomor);
        addRow(formPanel, gbc, 1, "Jenis Kendaraan", cmbJenis, "Merek", txtMerek);
        addRow(formPanel, gbc, 2, "Model", txtModel, "Tahun", txtTahun);
        addRow(formPanel, gbc, 3, "Tarif / Hari", txtTarifPerHari, "Status", cmbStatus);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnUbah);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnReset);
        buttonPanel.add(btnRefresh);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
        btnRefresh.addActionListener(e -> {
            loadJenisCombo();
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

    private void loadJenisCombo() {
        try {
            JenisKendaraan selected = (JenisKendaraan) cmbJenis.getSelectedItem();
            Integer selectedId = selected != null ? selected.getIdJenis() : null;

            cmbJenis.removeAllItems();
            List<JenisKendaraan> list = jenisDao.findAll();
            for (JenisKendaraan j : list) {
                cmbJenis.addItem(j);
                if (selectedId != null && j.getIdJenis() == selectedId) {
                    cmbJenis.setSelectedItem(j);
                }
            }
        } catch (SQLException ex) {
            showError("Gagal memuat jenis kendaraan: " + ex.getMessage());
        }
    }

    private void loadData() {
        try {
            currentList = kendaraanDao.findAll();
            tableModel.setRowCount(0);
            for (Kendaraan k : currentList) {
                tableModel.addRow(new Object[]{
                    k.getIdKendaraan(),
                    k.getNamaJenis(),
                    k.getPlatNomor(),
                    k.getMerek(),
                    k.getModel(),
                    k.getTahun(),
                    k.getTarifPerHari(),
                    k.getStatus()
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data kendaraan: " + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || currentList == null || row >= currentList.size()) {
            return;
        }
        Kendaraan k = currentList.get(row);
        txtId.setText(String.valueOf(k.getIdKendaraan()));
        txtPlatNomor.setText(k.getPlatNomor());
        txtMerek.setText(k.getMerek());
        txtModel.setText(k.getModel());
        txtTahun.setText(String.valueOf(k.getTahun()));
        txtTarifPerHari.setText(String.valueOf(k.getTarifPerHari()));
        cmbStatus.setSelectedItem(k.getStatus());

        for (int i = 0; i < cmbJenis.getItemCount(); i++) {
            JenisKendaraan item = cmbJenis.getItemAt(i);
            if (item.getIdJenis() == k.getIdJenis()) {
                cmbJenis.setSelectedIndex(i);
                break;
            }
        }
    }

    private void simpanData() {
        Kendaraan k = readForm(false);
        if (k == null) {
            return;
        }
        try {
            kendaraanDao.insert(k);
            JOptionPane.showMessageDialog(this, "Data kendaraan tersimpan.");
            resetForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal menyimpan kendaraan: " + ex.getMessage());
        }
    }

    private void ubahData() {
        Kendaraan k = readForm(true);
        if (k == null) {
            return;
        }
        try {
            if (kendaraanDao.update(k)) {
                JOptionPane.showMessageDialog(this, "Data kendaraan diperbarui.");
                resetForm();
                loadData();
            } else {
                showError("Data kendaraan tidak ditemukan.");
            }
        } catch (SQLException ex) {
            showError("Gagal mengubah kendaraan: " + ex.getMessage());
        }
    }

    private void hapusData() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            showError("Pilih baris kendaraan yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus kendaraan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            if (kendaraanDao.delete(id)) {
                JOptionPane.showMessageDialog(this, "Data kendaraan dihapus.");
                resetForm();
                loadData();
            } else {
                showError("Data kendaraan gagal dihapus.");
            }
        } catch (SQLException ex) {
            showError("Gagal menghapus kendaraan: " + ex.getMessage());
        }
    }

    private Kendaraan readForm(boolean requireId) {
        JenisKendaraan jenis = (JenisKendaraan) cmbJenis.getSelectedItem();
        if (jenis == null) {
            showError("Pilih jenis kendaraan terlebih dahulu.");
            return null;
        }

        String plat = txtPlatNomor.getText().trim().toUpperCase();
        String merek = txtMerek.getText().trim();
        String model = txtModel.getText().trim();
        String tahunText = txtTahun.getText().trim();
        String tarifText = txtTarifPerHari.getText().trim();
        String status = (String) cmbStatus.getSelectedItem();

        if (plat.isEmpty() || merek.isEmpty() || model.isEmpty()) {
            showError("Plat nomor, merek, dan model wajib diisi.");
            return null;
        }

        int tahun;
        double tarif;
        try {
            tahun = Integer.parseInt(tahunText);
            tarif = Double.parseDouble(tarifText);
            if (tahun < 1990 || tahun > 2035) {
                showError("Tahun kendaraan tidak valid.");
                return null;
            }
            if (tarif <= 0) {
                showError("Tarif per hari harus lebih dari 0.");
                return null;
            }
        } catch (NumberFormatException ex) {
            showError("Tahun dan tarif per hari harus berupa angka.");
            return null;
        }

        Kendaraan k = new Kendaraan();
        if (requireId) {
            if (txtId.getText().trim().isEmpty()) {
                showError("Pilih baris kendaraan terlebih dahulu.");
                return null;
            }
            k.setIdKendaraan(Integer.parseInt(txtId.getText().trim()));
        }
        k.setIdJenis(jenis.getIdJenis());
        k.setNamaJenis(jenis.getNamaJenis());
        k.setPlatNomor(plat);
        k.setMerek(merek);
        k.setModel(model);
        k.setTahun(tahun);
        k.setTarifPerHari(tarif);
        k.setStatus(status);
        return k;
    }

    private void resetForm() {
        txtId.setText("");
        txtPlatNomor.setText("");
        txtMerek.setText("");
        txtModel.setText("");
        txtTahun.setText("");
        txtTarifPerHari.setText("");
        if (cmbJenis.getItemCount() > 0) {
            cmbJenis.setSelectedIndex(0);
        }
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}