package com.college.dao;

import com.college.model.Announcement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDAO {

    // ADD ANNOUNCEMENT

    public void addAnnouncement(Announcement a) throws Exception {

        String sql = "INSERT INTO announcements "
                + "(title, description, category, posted_by, expiry_date) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, a.getTitle());

            ps.setString(2, a.getDescription());

            ps.setString(3, a.getCategory());

            ps.setString(4, a.getPostedBy());

            ps.setDate(5, a.getExpiryDate());

            ps.executeUpdate();
        }
    }

    // VIEW ANNOUNCEMENTS

    public List<Announcement> getAllAnnouncements() throws Exception {

        List<Announcement> list = new ArrayList<>();

        String sql = "SELECT * FROM announcements "
                + "WHERE status = 'Active' "
                + "AND (expiry_date IS NULL OR expiry_date >= CURDATE()) "
                + "ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Announcement a = new Announcement();

                a.setId(rs.getInt("announcement_id"));

                a.setTitle(rs.getString("title"));

                a.setDescription(rs.getString("description"));

                a.setCategory(rs.getString("category"));

                a.setPostedBy(rs.getString("posted_by"));

                a.setCreatedAt(rs.getTimestamp("created_at"));

                a.setExpiryDate(rs.getDate("expiry_date"));

                a.setStatus(rs.getString("status"));

                list.add(a);
            }
        }

        return list;
    }

    // DELETE ANNOUNCEMENT

    public void deleteAnnouncement(int id) throws Exception {

        String sql = "DELETE FROM announcements WHERE announcement_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            ps.executeUpdate();
        }
    }

    // UPDATE ANNOUNCEMENT

    public void updateAnnouncement(Announcement a) throws Exception {

        String sql = "UPDATE announcements SET "
                + "title=?, description=?, category=?, expiry_date=? "
                + "WHERE announcement_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, a.getTitle());

            ps.setString(2, a.getDescription());

            ps.setString(3, a.getCategory());

            ps.setDate(4, a.getExpiryDate());

            ps.setInt(5, a.getId());

            ps.executeUpdate();
        }
    }
}