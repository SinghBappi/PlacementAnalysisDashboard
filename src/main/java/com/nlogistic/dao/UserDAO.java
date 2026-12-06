package com.nlogistic.dao;

import com.nlogistic.model.User;
import java.util.List;
import java.util.Optional;

public interface UserDAO {
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long userId);
    Long createUser(User user);
    boolean updateUser(User user);
    boolean updatePassword(Long userId, String passwordHash);
    boolean updateStatus(Long userId, String status);
    List<User> findAll();
    List<User> findByRoleId(Integer roleId);
}
