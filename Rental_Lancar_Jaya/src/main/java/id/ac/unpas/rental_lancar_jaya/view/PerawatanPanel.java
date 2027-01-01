package id.ac.unpas.rental_lancar_jaya.view;

import id.ac.unpas.rental_lancar_jaya.dao.PerawatanDao;
import id.ac.unpas.rental_lancar_jaya.dao.impl.PerawatanDaoImpl;
import id.ac.unpas.rental_lancar_jaya.model.Perawatan;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PerawatanPanel extends JPanel {

    private final PerawatanDao dao = new PerawatanDaoImpl();

    private final JTextField txtIdKendaraan = new JTextField(8);
    private final JTextField txtTglMulai = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField txtTglSelesai = new JTextField("", 12);
    private final JTextField txtDeskripsi = new JTextField(24);
    private final JTextField txtBiaya = new JTextField("0", 12);
    private final JComboBox<String> cmbStatusServis = new JComboBox<>(new String[]{"BERJALAN", "SELESAI"});

    private final JButton btnSimpan = new JButton("Simpan Perawatan");
    private final JButton btnSelesai = new JButton("Tandai Selesai");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "ID Kendaraan", "Tgl Mulai", "Tgl Selesai", "Deskripsi", "Biaya", "Status Servis"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public PerawatanPanel(int idPenggunaAktif) {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        addRow(form, gbc, 0, "ID Kendaraan", txtIdKendaraan, "Tgl Mulai (YYYY-MM-DD)", txtTglMulai);
        addRow(form, gbc, 1, "Tgl Selesai (opsional)", txtTglSelesai, "Biaya", txtBiaya);
        addRow(form, gbc, 2, "Status Servis", cmbStatusServis, "Deskripsi", txtDeskripsi);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        actions.add(btnSimpan);
        actions.add(btnSelesai);
        actions.add(btnRefresh);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        form.add(actions, gbc);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnSelesai.addActionListener(e -> selesaikanTerpilih());
        btnRefresh.addActionListener(e -> loadData());
        loadData();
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

    private void loadData() {
        try {
            model.setRowCount(0);
            for (Perawatan p : dao.findAll()) {
                model.addRow(new Object[]{
                    p.getIdPerawatan(),
                    p.getIdKendaraan(),
                    p.getTglMulai(),
                    p.getTglSelesai(),
                    p.getDeskripsi(),
                    p.getBiaya(),
                    p.getStatusServis()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpan() {
        try {
            Perawatan p = new Perawatan();
            p.setIdKendaraan(Integer.parseInt(txtIdKendaraan.getText().trim()));
            p.setTglMulai(LocalDate.parse(txtTglMulai.getText().trim()));
            String selesaiText = txtTglSelesai.getText().trim();
            if (!selesaiText.isEmpty()) {
                p.setTglSelesai(LocalDate.parse(selesaiText));
            }
            p.setDeskripsi(txtDeskripsi.getText().trim());
            p.setBiaya(Double.parseDouble(txtBiaya.getText().trim()));
            p.setStatusServis((String) cmbStatusServis.getSelectedItem());

            dao.simpan(p);
            JOptionPane.showMessageDialog(this, "Data perawatan berhasil disimpan.");
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan perawatan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selesaikanTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris perawatan pada tabel terlebih dahulu.");
            return;
        }
        try {
            int idPerawatan = Integer.parseInt(String.valueOf(model.getValueAt(row, 0)));
            int idKendaraan = Integer.parseInt(String.valueOf(model.getValueAt(row, 1)));
            LocalDate tglSelesai = LocalDate.now();
            dao.selesaikan(idPerawatan, idKendaraan, tglSelesai, "TERSEDIA");
            JOptionPane.showMessageDialog(this, "Perawatan selesai dan status kendaraan dikembalikan ke TERSEDIA.");
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyelesaikan perawatan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}