package com.procuregov.dao;

import com.procuregov.model.User;
import java.util.List;

public interface UserDAO {
    User authenticate(String username, String passwordHash);
    User getUserById(int userId);
    User getUserByUsername(String username);
    User getUserByEmail(String email);
    List<User> getAllUsersByRole(String role);
    boolean createUser(User user);
    boolean updateUser(User user);
    boolean updateFailedAttempts(int userId, int attempts);
    boolean lockUserAccount(int userId);
    boolean unlockUserAccount(int userId);
    String generateRegistrationNumber();
    List<User> getSuppliersWhoBidOnTender(int tenderId);
}
