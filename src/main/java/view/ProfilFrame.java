
package view;

import dao.UserDAO;
import model.User;
import util.UserSession;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.image.BufferedImage;

public class ProfilFrame extends JFrame {

    private final UserDAO dao = new UserDAO();

    // Form data profil
    private final JTextField txtUsername = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtNoHp = new JTextField();

    private final JLabel lblRole = new JLabel("-");
    private final JLabel lblStatus = new JLabel("-");

    // Foto profil
    private final JLabel lblFoto = new JLabel(
            "Belum ada foto", SwingConstants.CENTER
    );

    private File selectedPhoto;

    // Form ganti password
    private final JPasswordField txtPasswordLama = new JPasswordField();
    private final JPasswordField txtPasswordBaru = new JPasswordField();
    private final JPasswordField txtKonfirmasi = new JPasswordField();

    public ProfilFrame() {
        super("Profil Saya - SIKURSUS");

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        ViewUtil.setupFrame(this, 760, 700);

        buildUI();
        loadProfile();
    }

    private void buildUI() {

        JPanel root = ViewUtil.root("Profil Saya");
        JPanel body = ViewUtil.body();

        // INFORMASI AKUN
        JPanel account = ViewUtil.formPanel();

        txtUsername.setEditable(false);

        ViewUtil.addFormRow(account, 0, "Username", txtUsername);
        ViewUtil.addFormRow(account, 1, "Role", lblRole);
        ViewUtil.addFormRow(account, 2, "Status Akun", lblStatus);

        // DATA PRIBADI
        JPanel personal = ViewUtil.formPanel();

        ViewUtil.addFormRow(personal, 0, "Nama Lengkap", txtNama);
        ViewUtil.addFormRow(personal, 1, "Email", txtEmail);
        ViewUtil.addFormRow(personal, 2, "Nomor HP", txtNoHp);

        // PANEL FOTO
        JPanel photoPanel = new JPanel();
        photoPanel.setLayout(
                new BoxLayout(photoPanel, BoxLayout.Y_AXIS)
        );

        photoPanel.setBackground(ViewUtil.CARD);
        photoPanel.setPreferredSize(new Dimension(170, 190));

        lblFoto.setPreferredSize(new Dimension(145, 145));
        lblFoto.setMinimumSize(new Dimension(145, 145));
        lblFoto.setMaximumSize(new Dimension(145, 145));
        lblFoto.setBorder(
                BorderFactory.createLineBorder(ViewUtil.BORDER)
        );
        lblFoto.setAlignmentX(CENTER_ALIGNMENT);

        JButton btnPilihFoto =
                ViewUtil.primaryButton("Pilih Foto");

        btnPilihFoto.setAlignmentX(CENTER_ALIGNMENT);
        btnPilihFoto.addActionListener(e -> choosePhoto());

        photoPanel.add(lblFoto);
        photoPanel.add(Box.createVerticalStrut(10));
        photoPanel.add(btnPilihFoto);

        // TOMBOL SIMPAN
        JButton btnSimpan =
                ViewUtil.successButton("Simpan Profil");

        btnSimpan.addActionListener(e -> saveProfile());

        JPanel profileContent =
                new JPanel(new BorderLayout(10, 8));

        profileContent.setBackground(ViewUtil.CARD);

        profileContent.add(account, BorderLayout.NORTH);
        profileContent.add(personal, BorderLayout.CENTER);
        profileContent.add(photoPanel, BorderLayout.EAST);
        profileContent.add(
                ViewUtil.actionPanel(btnSimpan),
                BorderLayout.SOUTH
        );

        // GANTI PASSWORD
        JPanel password = ViewUtil.formPanel();

        ViewUtil.addFormRow(
                password, 0, "Password Lama", txtPasswordLama
        );

        ViewUtil.addFormRow(
                password, 1, "Password Baru", txtPasswordBaru
        );

        ViewUtil.addFormRow(
                password, 2, "Konfirmasi Password", txtKonfirmasi
        );

        JButton btnGanti =
                ViewUtil.primaryButton("Ganti Password");

        btnGanti.addActionListener(e -> changePassword());

        JPanel passwordContent =
                new JPanel(new BorderLayout());

        passwordContent.setBackground(ViewUtil.CARD);
        passwordContent.add(password, BorderLayout.CENTER);
        passwordContent.add(
                ViewUtil.actionPanel(btnGanti),
                BorderLayout.SOUTH
        );

        // SUSUN HALAMAN
        body.add(
                ViewUtil.section(
                        "Informasi Akun dan Data Pribadi",
                        profileContent
                ),
                BorderLayout.NORTH
        );

        body.add(
                ViewUtil.section(
                        "Ganti Password",
                        passwordContent
                ),
                BorderLayout.CENTER
        );

        // SCROLLBAR
        JScrollPane scroll = new JScrollPane(body);

        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(ViewUtil.BG);

        scroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
    }

    // MEMILIH FOTO
    private void choosePhoto() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Pilih Foto Profil");

        FileNameExtensionFilter filter =
                new FileNameExtensionFilter(
                        "File Gambar (JPG, JPEG, PNG, GIF)",
                        "jpg", "jpeg", "png", "gif"
                );

        chooser.setFileFilter(filter);

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            try {

                BufferedImage image = ImageIO.read(file);

                if (image == null) {
                    JOptionPane.showMessageDialog(
                            this,
                            "File yang dipilih bukan gambar yang valid."
                    );
                    return;
                }

                selectedPhoto = file;
                showPhoto(image);

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Gagal membaca foto: " + ex.getMessage()
                );
            }
        }
    }

    // MENAMPILKAN PREVIEW FOTO
    private void showPhoto(BufferedImage image) {

        int maxWidth = 140;
        int maxHeight = 140;

        double scale = Math.min(
                (double) maxWidth / image.getWidth(),
                (double) maxHeight / image.getHeight()
        );

        int width = (int) (image.getWidth() * scale);
        int height = (int) (image.getHeight() * scale);

        Image scaled = image.getScaledInstance(
                width,
                height,
                Image.SCALE_SMOOTH
        );

        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(scaled));
    }

    // MENYIMPAN FOTO KE FOLDER PROJECT
    private String copySelectedPhoto(int idUser)
            throws IOException {

        if (selectedPhoto == null) {
            User current = UserSession.getCurrentUser();
            return current.getFotoProfil();
        }

        String fileName = selectedPhoto.getName();

        int dot = fileName.lastIndexOf(".");

        if (dot < 0) {
            throw new IOException("Format foto tidak valid.");
        }

        String extension = fileName
                .substring(dot + 1)
                .toLowerCase();

        Path folder = Paths.get("uploads", "profil");

        Files.createDirectories(folder);

        Path destination = folder.resolve(
                "user_" + idUser + "." + extension
        );

        Files.copy(
                selectedPhoto.toPath(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
        );

        return destination.toString().replace("\\", "/");
    }

    // MEMUAT DATA PROFIL
    private void loadProfile() {

        User current = UserSession.getCurrentUser();

        if (current == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Sesi pengguna tidak ditemukan."
            );

            dispose();
            return;
        }

        try {

            User user = dao.findById(current.getIdUser());

            if (user == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Data pengguna tidak ditemukan."
                );

                return;
            }

            UserSession.setCurrentUser(user);

            txtUsername.setText(user.getUsername());

            lblRole.setText(user.getRole());

            lblStatus.setText(
                    user.isAktif() ? "Aktif" : "Nonaktif"
            );

            txtNama.setText(user.getNamaLengkap());
            txtEmail.setText(user.getEmail());
            txtNoHp.setText(user.getNoHp());

            // Tampilkan foto yang tersimpan
            selectedPhoto = null;
            displaySavedPhoto(user.getFotoProfil());

        } catch (SQLException ex) {

            ViewUtil.sqlError(
                    this,
                    "Memuat profil",
                    ex
            );
        }
    }

    // MENAMPILKAN FOTO DARI DATABASE
    private void displaySavedPhoto(String photoPath) {

        lblFoto.setIcon(null);
        lblFoto.setText("Belum ada foto");

        if (photoPath == null || photoPath.trim().isEmpty()) {
            return;
        }

        try {

            File file = new File(photoPath);

            if (!file.exists()) {
                return;
            }

            BufferedImage image = ImageIO.read(file);

            if (image != null) {
                showPhoto(image);
            }

        } catch (IOException ex) {

            lblFoto.setText("Foto tidak tersedia");
        }
    }

    // MENYIMPAN PROFIL
    private void saveProfile() {

        User current = UserSession.getCurrentUser();

        if (current == null) return;

        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nama lengkap wajib diisi."
            );

            return;
        }

        try {

            // Simpan foto jika pengguna memilih foto baru
            String fotoProfil =
                    copySelectedPhoto(current.getIdUser());

            dao.updateProfile(
                    current.getIdUser(),
                    current.getUsername(),
                    nama,
                    email,
                    noHp,
                    fotoProfil
            );

            User updated = dao.findById(current.getIdUser());

            if (updated != null) {
                UserSession.setCurrentUser(updated);
            }

            selectedPhoto = null;

            JOptionPane.showMessageDialog(
                    this,
                    "Profil berhasil diperbarui."
            );

            loadProfile();

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan foto: " + ex.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (SQLException ex) {

            ViewUtil.sqlError(
                    this,
                    "Menyimpan profil",
                    ex
            );
        }
    }

    // MENGGANTI PASSWORD
    private void changePassword() {

        User current = UserSession.getCurrentUser();

        if (current == null) return;

        char[] lama = txtPasswordLama.getPassword();
        char[] baru = txtPasswordBaru.getPassword();
        char[] konfirmasi = txtKonfirmasi.getPassword();

        try {

            if (lama.length == 0
                    || baru.length == 0
                    || konfirmasi.length == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Semua kolom password wajib diisi."
                );

                return;
            }

            if (baru.length < 6) {

                JOptionPane.showMessageDialog(
                        this,
                        "Password baru minimal 6 karakter."
                );

                return;
            }

            if (!Arrays.equals(baru, konfirmasi)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Konfirmasi password tidak cocok."
                );

                return;
            }

            boolean berhasil = dao.changePassword(
                    current.getIdUser(),
                    lama,
                    baru
            );

            if (berhasil) {

                JOptionPane.showMessageDialog(
                        this,
                        "Password berhasil diganti."
                );

                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasi.setText("");

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Password lama salah."
                );
            }

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage()
            );

        } catch (SQLException ex) {

            ViewUtil.sqlError(
                    this,
                    "Mengganti password",
                    ex
            );

        } finally {

            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }
}
