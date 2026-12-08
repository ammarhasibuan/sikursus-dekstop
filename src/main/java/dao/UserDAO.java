
package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.User;
import util.PasswordUtil;

public class UserDAO {

    // Login user
    public User authenticate(String username, char[] password)
            throws SQLException {

        String sql = "SELECT id_user, username, password_hash, role, aktif, "
                   + "nama_lengkap, email, no_hp, foto_profil "
                   + "FROM users WHERE username=? AND aktif=1";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() &&
                    PasswordUtil.verify(password, rs.getString("password_hash"))) {

                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    // Mengambil profil berdasarkan ID user
    public User findById(int id) throws SQLException {

        String sql = "SELECT id_user, username, role, aktif, "
                   + "nama_lengkap, email, no_hp, foto_profil "
                   + "FROM users WHERE id_user=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    // Mengubah data profil user
    public boolean updateProfile(int id, String username,
            String namaLengkap, String email,
            String noHp, String fotoProfil) throws SQLException {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username wajib diisi");
        }

        String sql = "UPDATE users SET username=?, nama_lengkap=?, "
                   + "email=?, no_hp=?, foto_profil=? WHERE id_user=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, namaLengkap == null ? "" : namaLengkap.trim());
            ps.setString(3, email == null ? "" : email.trim());
            ps.setString(4, noHp == null ? "" : noHp.trim());
            ps.setString(5, fotoProfil == null ? "" : fotoProfil.trim());
            ps.setInt(6, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Mengganti password dengan verifikasi password lama
    public boolean changePassword(int id, char[] oldPassword,
            char[] newPassword) throws SQLException {

        if (oldPassword == null || oldPassword.length == 0) {
            throw new IllegalArgumentException("Password lama wajib diisi");
        }

        if (newPassword == null || newPassword.length < 6) {
            throw new IllegalArgumentException(
                "Password baru minimal 6 karakter"
            );
        }

        String sqlSelect =
            "SELECT password_hash FROM users WHERE id_user=?";

        String storedHash;

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlSelect)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }

                storedHash = rs.getString("password_hash");
            }
        }

        // Memeriksa password lama
        if (!PasswordUtil.verify(oldPassword, storedHash)) {
            return false;
        }

        // Password baru tidak boleh sama dengan password lama
        if (PasswordUtil.verify(newPassword, storedHash)) {
            throw new IllegalArgumentException(
                "Password baru tidak boleh sama dengan password lama"
            );
        }

        // Membuat hash password baru
        String newHash = PasswordUtil.hash(newPassword);

        String sqlUpdate =
            "UPDATE users SET password_hash=? WHERE id_user=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlUpdate)) {

            ps.setString(1, newHash);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Mengubah hash data ResultSet menjadi objek User
    private User mapUser(ResultSet rs) throws SQLException {

        return new User(
            rs.getInt("id_user"),
            rs.getString("username"),
            rs.getString("role"),
            rs.getBoolean("aktif"),
            rs.getString("nama_lengkap"),
            rs.getString("email"),
            rs.getString("no_hp"),
            rs.getString("foto_profil")
        );
    }

    // Menampilkan seluruh user
    public List<User> findAll() throws SQLException {

        List<User> out = new ArrayList<>();

        String sql =
            "SELECT id_user,username,role,aktif FROM users ORDER BY username";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.add(new User(
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getBoolean(4)
                ));
            }
        }

        return out;
    }

    // Membuat user baru
    public void create(String username, char[] password,
            String role, boolean aktif) throws SQLException {

        String sql =
            "INSERT INTO users(username,password_hash,role,aktif) "
            + "VALUES (?,?,?,?)";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, PasswordUtil.hash(password));
            ps.setString(3, role);
            ps.setBoolean(4, aktif);

            ps.executeUpdate();
        }
    }

    // Mengubah role dan status user
    public boolean updateRoleStatus(int id, String role,
            boolean aktif) throws SQLException {

        String sql =
            "UPDATE users SET role=?,aktif=? WHERE id_user=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, role);
            ps.setBoolean(2, aktif);
            ps.setInt(3, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Reset password oleh admin
    public boolean resetPassword(int id, char[] password)
            throws SQLException {

        String sql =
            "UPDATE users SET password_hash=? WHERE id_user=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, PasswordUtil.hash(password));
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Menghapus user
    public boolean delete(int id) throws SQLException {

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM users WHERE id_user=?")) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}
