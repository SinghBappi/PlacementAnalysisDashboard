package com.nlogistic.dao;

import com.nlogistic.model.Permission;
import java.util.List;
import java.util.Set;

public interface PermissionDAO {
    List<Permission> findAll();
    List<Permission> getPermissionsByRoleId(Integer roleId);
    Set<String> getPermissionNamesByRoleId(Integer roleId);
    boolean hasPermission(Integer roleId, String permissionName);
}
