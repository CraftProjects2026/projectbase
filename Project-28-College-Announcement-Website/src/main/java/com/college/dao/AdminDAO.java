package com.college.dao;

import java.sql.*;

import org.mindrot.jbcrypt.BCrypt;

public class AdminDAO {

    public void createDefaultAdminIfMissing() throws Exception {

        String check = "SELECT COUNT(*) FROM admin";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(check);
             ResultSet rs = ps.executeQuery()) {

            rs.next();

            if (rs.getInt(1) == 0) {

                String sql = "INSERT INTO admin "
                        + "(username, password_hash) VALUES (?, ?)";

                try (PreparedStatement insert = con.prepareStatement(sql)) {

                    insert.setString(1, "admin");

                    insert.setString(
                        2,
                        BCrypt.hashpw("Admin@123", BCrypt.gensalt())
                    );

                    insert.executeUpdate();
                }
            }
        }
    }

    public boolean login(String username, String password)
            throws Exception {

        String sql = "SELECT password_hash FROM admin WHERE username=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return BCrypt.checkpw(
                        password,
                        rs.getString("password_hash")
                    );
                }
            }
        }

        return false;
    }
}