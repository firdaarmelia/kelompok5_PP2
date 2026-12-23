package id.ac.unpas.rental_lancar_jaya.view;

import id.ac.unpas.rental_lancar_jaya.dao.PelangganDao;
import id.ac.unpas.rental_lancar_jaya.dao.impl.PelangganDaoImpl;
import id.ac.unpas.rental_lancar_jaya.model.Pelanggan;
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

public class PelangganPanel extends JPanel {

    private final PelangganDao pelangganDao = new PelangganDaoImpl();

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtNik = new JTextField(18);
    private final JTextField txtNama = new JTextField(22);
    private final JTextField txtNoHp = new JTextField(16);
    private final JTextField txtNoSim = new JTextField(18);
    private final JTextField txtAlamat = new JTextField(36);

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "NIK", "Nama Lengkap", "No. HP", "No. SIM", "Alamat"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private List<Pelanggan> currentList;

    public PelangganPanel() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        txtId.setEditable(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 6);
        gbc.anchor = GridBagConstraints.WEST;

        addRow(formPanel, gbc, 0, "ID", txtId, "NIK", txtNik);
        addRow(formPanel, gbc, 1, "Nama Lengkap", txtNama, "No. HP", txtNoHp);
        addRow(formPanel, gbc, 2, "No. SIM", txtNoSim, "Alamat", txtAlamat);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnUbah);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnReset);
        buttonPanel.add(btnRefresh);

        gbc.gridx = 0;
        gbc.gridy = 3;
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
        btnRefresh.addActionListener(e -> loadData());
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

    private void loadData() {
        try {
            currentList = pelangganDao.findAll();
            tableModel.setRowCount(0);
            for (Pelanggan p : currentList) {
                tableModel.addRow(new Object[]{
                    p.getIdPelanggan(),
                    p.getNik(),
                    p.getNamaLengkap(),
                    p.getNoHp(),
                    p.getNoSim(),
                    p.getAlamat()
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data pelanggan: " + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0 || currentList == null || row >= currentList.size()) {
            return;
        }
        Pelanggan p = currentList.get(row);
        txtId.setText(String.valueOf(p.getIdPelanggan()));
        txtNik.setText(p.getNik());
        txtNama.setText(p.getNamaLengkap());
        txtNoHp.setText(p.getNoHp());
        txtNoSim.setText(p.getNoSim());
        txtAlamat.setText(p.getAlamat());
    }

    private void simpanData() {
        Pelanggan p = readForm(false);
        if (p == null) {
            return;
        }
        try {
            pelangganDao.insert(p);
            JOptionPane.showMessageDialog(this, "Data pelanggan tersimpan.");
            resetForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal menyimpan pelanggan: " + ex.getMessage());
        }
    }

    private void ubahData() {
        Pelanggan p = readForm(true);
        if (p == null) {
            return;
        }
        try {
            if (pelangganDao.update(p)) {
                JOptionPane.showMessageDialog(this, "Data pelanggan diperbarui.");
                resetForm();
                loadData();
            } else {
                showError("Data pelanggan tidak ditemukan.");
            }
        } catch (SQLException ex) {
            showError("Gagal mengubah pelanggan: " + ex.getMessage());
        }
    }

    private void hapusData() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            showError("Pilih baris pelanggan yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus data pelanggan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            if (pelangganDao.delete(id)) {
                JOptionPane.showMessageDialog(this, "Data pelanggan dihapus.");
                resetForm();
                loadData();
            } else {
                showError("Data pelanggan gagal dihapus.");
            }
        } catch (SQLException ex) {
            showError("Gagal menghapus pelanggan: " + ex.getMessage());
        }
    }

    private Pelanggan readForm(boolean requireId) {
        String nik = txtNik.getText().trim();
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String noSim = txtNoSim.getText().trim();
        String alamat = txtAlamat.getText().trim();

        if (nik.isEmpty() || nama.isEmpty() || noHp.isEmpty()) {
            showError("NIK, nama lengkap, dan no. HP wajib diisi.");
            return null;
        }

        Pelanggan p = new Pelanggan();
        if (requireId) {
            if (txtId.getText().trim().isEmpty()) {
                showError("Pilih baris pelanggan terlebih dahulu.");
                return null;
            }
            p.setIdPelanggan(Integer.parseInt(txtId.getText().trim()));
        }
        p.setNik(nik);
        p.setNamaLengkap(nama);
        p.setNoHp(noHp);
        p.setNoSim(noSim);
        p.setAlamat(alamat);
        return p;
    }

    private void resetForm() {
        txtId.setText("");
        txtNik.setText("");
        txtNama.setText("");
        txtNoHp.setText("");
        txtNoSim.setText("");
        txtAlamat.setText("");
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}