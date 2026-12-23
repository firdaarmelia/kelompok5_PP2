package id.ac.unpas.rental_lancar_jaya.view;

import id.ac.unpas.rental_lancar_jaya.dao.PenggunaDao;
import id.ac.unpas.rental_lancar_jaya.dao.impl.PenggunaDaoImpl;
import id.ac.unpas.rental_lancar_jaya.model.Pengguna;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class LoginFrame extends JFrame {

    private final PenggunaDao penggunaDao = new PenggunaDaoImpl();
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnLogin = new JButton("Masuk");

    public LoginFrame() {
        setTitle("Login - Rental Lancar Jaya");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 220);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Username"), gbc);

        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Password"), gbc);

        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(btnLogin, gbc);

        add(panel, BorderLayout.CENTER);

        btnLogin.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnLogin);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnLogin.setEnabled(false);
        try {
            Optional<Pengguna> hasil = penggunaDao.authenticate(username, password);
            if (hasil.isPresent()) {
                Pengguna user = hasil.get();
                JOptionPane.showMessageDialog(
                        this,
                        "Selamat datang, " + user.getNamaLengkap() + " (" + user.getRole() + ")",
                        "Login Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );
                new MainFrame(user.getIdPengguna(), user.getUsername(), user.getRole()).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username atau password salah.", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Throwable ex) {
            ex.printStackTrace();
            String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            JOptionPane.showMessageDialog(this, "Gagal proses login: " + msg, "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            btnLogin.setEnabled(true);
            txtPassword.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}