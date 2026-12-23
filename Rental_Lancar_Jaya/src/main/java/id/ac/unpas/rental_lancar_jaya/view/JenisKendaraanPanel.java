package id.ac.unpas.rental_lancar_jaya.view;

import id.ac.unpas.rental_lancar_jaya.dao.JenisKendaraanDao;
import id.ac.unpas.rental_lancar_jaya.dao.impl.JenisKendaraanDaoImpl;
import id.ac.unpas.rental_lancar_jaya.model.JenisKendaraan;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class JenisKendaraanPanel extends JPanel {

    private final JenisKendaraanDao jenisDao = new JenisKendaraanDaoImpl();

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtNamaJenis = new JTextField(22);
    private final JTextField txtDendaPerHari = new JTextField(14);

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Jenis", "Denda / Hari"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private List<JenisKendaraan> currentList;

    public JenisKendaraanPanel() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        txtId.setEditable(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("ID"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Nama Jenis"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtNamaJenis, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Denda / Hari"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtDendaPerHari, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnUbah);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnReset);
        buttonPanel.add(btnRefresh);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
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
        btnRefresh.addActionListener(e -> loadData());
    }

    private void loadData() {
        try {
            currentList = jenisDao.findAll();
            tableModel.setRowCount(0);
            for (JenisKendaraan item : currentList) {
                tableModel.addRow(new Object[]{
                    item.getIdJenis(),
                    item.getNamaJenis(),
                    item.getDendaPerHari()
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data jenis kendaraan: " + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || currentList == null || row >= currentList.size()) {
            return;
        }
        JenisKendaraan item = currentList.get(row);
        txtId.setText(String.valueOf(item.getIdJenis()));
        txtNamaJenis.setText(item.getNamaJenis());
        txtDendaPerHari.setText(String.valueOf(item.getDendaPerHari()));
    }

    private void simpanData() {
        JenisKendaraan item = readForm(false);
        if (item == null) {
            return;
        }
        try {
            jenisDao.insert(item);
            JOptionPane.showMessageDialog(this, "Data jenis kendaraan tersimpan.");
            resetForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void ubahData() {
        JenisKendaraan item = readForm(true);
        if (item == null) {
            return;
        }
        try {
            if (jenisDao.update(item)) {
                JOptionPane.showMessageDialog(this, "Data jenis kendaraan diperbarui.");
                resetForm();
                loadData();
            } else {
                showError("Data tidak ditemukan untuk diubah.");
            }
        } catch (SQLException ex) {
            showError("Gagal mengubah data: " + ex.getMessage());
        }
    }

    private void hapusData() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            showError("Pilih baris data yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus jenis kendaraan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            if (jenisDao.delete(id)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
                resetForm();
                loadData();
            } else {
                showError("Data gagal dihapus.");
            }
        } catch (SQLException ex) {
            showError("Gagal menghapus data (cek apakah masih dipakai kendaraan): " + ex.getMessage());
        }
    }

    private JenisKendaraan readForm(boolean requireId) {
        String nama = txtNamaJenis.getText().trim();
        String dendaText = txtDendaPerHari.getText().trim();

        if (nama.isEmpty()) {
            showError("Nama jenis wajib diisi.");
            return null;
        }

        double denda;
        try {
            denda = Double.parseDouble(dendaText);
            if (denda < 0) {
                showError("Denda per hari tidak boleh negatif.");
                return null;
            }
        } catch (NumberFormatException ex) {
            showError("Format denda per hari harus berupa angka.");
            return null;
        }

        JenisKendaraan item = new JenisKendaraan();
        if (requireId) {
            if (txtId.getText().trim().isEmpty()) {
                showError("Pilih baris data terlebih dahulu.");
                return null;
            }
            item.setIdJenis(Integer.parseInt(txtId.getText().trim()));
        }
        item.setNamaJenis(nama);
        item.setDendaPerHari(denda);
        return item;
    }

    private void resetForm() {
        txtId.setText("");
        txtNamaJenis.setText("");
        txtDendaPerHari.setText("");
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}