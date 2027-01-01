package id.ac.unpas.rental_lancar_jaya.view;

import id.ac.unpas.rental_lancar_jaya.dao.SerahTerimaDao;
import id.ac.unpas.rental_lancar_jaya.dao.impl.SerahTerimaDaoImpl;
import id.ac.unpas.rental_lancar_jaya.model.SerahTerima;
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

public class SerahTerimaPanel extends JPanel {

    private final SerahTerimaDao dao = new SerahTerimaDaoImpl();

    private final JTextField txtIdBooking = new JTextField(10);
    private final JTextField txtTglSerah = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField txtKmAwal = new JTextField("0", 10);
    private final JComboBox<String> cmbKondisiAwal = new JComboBox<>(
            new String[]{"BAIK", "LECET_RINGAN", "PERLU_CEK"});

    private final JButton btnSimpan = new JButton("Simpan Serah Terima");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID Serah", "ID Booking", "Tgl Serah", "KM Awal", "Kondisi Awal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public SerahTerimaPanel(int idPenggunaAktif) {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        addRow(form, gbc, 0, "ID Booking", txtIdBooking, "Tgl Serah (YYYY-MM-DD)", txtTglSerah);
        addRow(form, gbc, 1, "KM Awal", txtKmAwal, "Kondisi Awal", cmbKondisiAwal);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        actions.add(btnSimpan);
        actions.add(btnRefresh);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        form.add(actions, gbc);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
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
            for (SerahTerima s : dao.findAll()) {
                model.addRow(new Object[]{
                    s.getIdSerah(),
                    s.getIdBooking(),
                    s.getTglSerah(),
                    s.getKmAwal(),
                    s.getKondisiAwal()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpan() {
        try {
            SerahTerima s = new SerahTerima();
            s.setIdBooking(Integer.parseInt(txtIdBooking.getText().trim()));
            s.setTglSerah(LocalDate.parse(txtTglSerah.getText().trim()));
            s.setKmAwal(Integer.parseInt(txtKmAwal.getText().trim()));
            s.setKondisiAwal((String) cmbKondisiAwal.getSelectedItem());

            dao.simpan(s);
            JOptionPane.showMessageDialog(this, "Serah terima berhasil disimpan.");
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}