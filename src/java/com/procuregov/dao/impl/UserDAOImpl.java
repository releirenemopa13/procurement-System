package com.procuregov.dao.impl;

import com.procuregov.dao.UserDAO;
import com.procuregov.model.User;
import com.procuregov.util.DBConnectionPool;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserDAOImpl implements UserDAO {
    private static final Logger LOGGER = Logger.getLogger(UserDAOImpl.class.getName());

    @Override
    public User authenticate(String username, String passwordHash) {
        String sql = "SELECT * FROM user WHERE username = ? AND password_hash = ?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return extractUserFromResultSet(rs);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Authentication error", e);
        }
        return null;
    }

    @Override
    public User getUserById(int userId) {
        String sql = "SELECT * FROM user WHERE user_id = ?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return extractUserFromResultSet(rs);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting user by ID", e);
        }
        return null;
    }

    @Override
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return extractUserFromResultSet(rs);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting user by username", e);
        }
        return null;
    }

    @Override
    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM user WHERE email = ?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return extractUserFromResultSet(rs);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting user by email", e);
        }
        return null;
    }

    @Override
    public List<User> getAllUsersByRole(String role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM user WHERE role = ?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) users.add(extractUserFromResultSet(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting users by role", e);
        }
        return users;
    }

    @Override
    public boolean createUser(User user) {
        String sql = "INSERT INTO user (username, password_hash, full_name, email, role, registration_number, physical_address, contact_number) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getEmail());
            pstmt.setString(5, user.getRole());
            pstmt.setString(6, user.getRegistrationNumber());
            pstmt.setString(7, user.getPhysicalAddress());
            pstmt.setString(8, user.getContactNumber());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) user.setUserId(rs.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating user", e);
        }
        return false;
    }

    @Override
    public boolean updateUser(User user) {
        String sql = "UPDATE user SET full_name=?, email=?, physical_address=?, contact_number=? WHERE user_id=?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPhysicalAddress());
            pstmt.setString(4, user.getContactNumber());
            pstmt.setInt(5, user.getUserId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating user", e);
        }
        return false;
    }

    @Override
    public boolean updateFailedAttempts(int userId, int attempts) {
        String sql = "UPDATE user SET failed_login_attempts=? WHERE user_id=?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, attempts);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating failed attempts", e);
        }
        return false;
    }

    @Override
    public boolean lockUserAccount(int userId) {
        String sql = "UPDATE user SET is_locked=TRUE WHERE user_id=?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error locking account", e);
        }
        return false;
    }

    @Override
    public boolean unlockUserAccount(int userId) {
        String sql = "UPDATE user SET is_locked=FALSE, failed_login_attempts=0 WHERE user_id=?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error unlocking account", e);
        }
        return false;
    }

    @Override
    public String generateRegistrationNumber() {
        String sql = "SELECT MAX(CAST(SUBSTRING(registration_number,5) AS UNSIGNED)) as max_num FROM user WHERE registration_number LIKE 'REG-%'";
        try (Connection conn = DBConnectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            int next = 1;
            if (rs.next() && rs.getInt("max_num") > 0) next = rs.getInt("max_num") + 1;
            return String.format("REG-%04d", next);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error generating registration number", e);
        }
        return "REG-0001";
    }

    @Override
    public List<User> getSuppliersWhoBidOnTender(int tenderId) {
        List<User> suppliers = new ArrayList<>();
        String sql = "SELECT DISTINCT u.* FROM user u JOIN bid b ON u.user_id = b.supplier_id WHERE b.tender_id=?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, tenderId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) suppliers.add(extractUserFromResultSet(rs));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting suppliers who bid", e);
        }
        return suppliers;
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        user.setRegistrationNumber(rs.getString("registration_number"));
        user.setPhysicalAddress(rs.getString("physical_address"));
        user.setContactNumber(rs.getString("contact_number"));
        user.setLocked(rs.getBoolean("is_locked"));
        user.setFailedLoginAttempts(rs.getInt("failed_login_attempts"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}