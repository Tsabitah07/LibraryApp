package com.library.dao;

import com.library.model.Member;
import com.library.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Object Relational Mapping untuk Member
 */
public class MemberDAO implements GenericDAO<Member> {

    private final Connection conn;

    public MemberDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        return new Member(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            Member.MemberType.valueOf(rs.getString("member_type"))
        );
    }

    @Override
    public void save(Member member) {
        String sql = "INSERT INTO members (name, email, phone, member_type, created_at) VALUES (?,?,?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getPhone());
            ps.setString(4, member.getMemberType().name());
            ps.setString(5, member.getCreatedAt());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal simpan anggota: " + e.getMessage());
        }
    }

    @Override
    public void update(Member member) {
        String sql = "UPDATE members SET name=?, email=?, phone=?, member_type=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getPhone());
            ps.setString(4, member.getMemberType().name());
            ps.setInt(5, member.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal update anggota: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM members WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal hapus anggota: " + e.getMessage());
        }
    }

    @Override
    public Optional<Member> findById(int id) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM members WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Member> findAll() {
        List<Member> members = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM members ORDER BY name")) {
            while (rs.next()) members.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return members;
    }
}
