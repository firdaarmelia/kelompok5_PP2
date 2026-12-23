package id.ac.unpas.rental_lancar_jaya.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {

    private final int idPenggunaAktif;
    private final String usernameAktif;
    private final String peranAktif;

    public MainFrame() {
        this(1, "admin", "ADMIN");
    }

    public MainFrame(int idPenggunaAktif, String usernameAktif, String peranAktif) {
        this.idPenggunaAktif = idPenggunaAktif;
        this.usernameAktif = usernameAktif;
        this.peranAktif = peranAktif;
        initComponents();
    }

    private void initComponents() {
        setTitle("Rental Lancar Jaya - Sistem Manajemen Rental");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new BorderLayout());
        JLabel lblInfo = new JLabel(
                "  Login sebagai: " + usernameAktif + " (" + peranAktif + ") | ID: " + idPenggunaAktif);
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        rightPanel.add(btnLogout);

        topBar.add(lblInfo, BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Jenis Kendaraan", new JenisKendaraanPanel());
        tabs.addTab("Kendaraan", new KendaraanPanel());
        tabs.addTab("Pelanggan", new PelangganPanel());
        tabs.addTab("Booking", new BookingPanel(idPenggunaAktif));

        // Slot modul Marsha (aktifkan setelah panel milik Marsha tersedia):
        // tabs.addTab("Serah Terima", new SerahTerimaPanel(idPenggunaAktif));
        // tabs.addTab("Pengembalian & Denda", new PengembalianPanel(idPenggunaAktif));
        // tabs.addTab("Perawatan", new PerawatanPanel(idPenggunaAktif));

        add(tabs, BorderLayout.CENTER);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin logout?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        dispose();
        new LoginFrame().setVisible(true);
    }
}