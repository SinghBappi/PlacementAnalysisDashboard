package com.nlogistic.dao;

import com.nlogistic.model.Role;
import java.util.List;
import java.util.Optional;

public interface RoleDAO {
    Optional<Role> findById(Integer roleId);
    Optional<Role> findByName(String roleName);
    List<Role> findAll();
}
