package com.nlogistic.service;

import com.nlogistic.dao.PermissionDAO;
import com.nlogistic.dao.RoleDAO;
import com.nlogistic.dao.impl.PermissionDAOImpl;
import com.nlogistic.dao.impl.RoleDAOImpl;
import com.nlogistic.model.User;
import java.util.Set;

public class AuthorizationService {
    private final PermissionDAO permissionDAO;
    private final RoleDAO roleDAO;

    public AuthorizationService() {
        this.permissionDAO = new PermissionDAOImpl();
        this.roleDAO = new RoleDAOImpl();
    }

    public AuthorizationService(PermissionDAO permissionDAO, RoleDAO roleDAO) {
        this.permissionDAO = permissionDAO;
        this.roleDAO = roleDAO;
    }

    public boolean hasPermission(User user, String permissionName) {
        if (user == null || permissionName == null) {
            return false;
        }
        return permissionDAO.hasPermission(user.getRoleId(), permissionName);
    }

    public boolean hasRole(User user, String roleName) {
        if (user == null || roleName == null) {
            return false;
        }
        return roleDAO.findById(user.getRoleId())
                .map(role -> roleName.equalsIgnoreCase(role.getRoleName()))
                .orElse(false);
    }

    public Set<String> getUserPermissions(User user) {
        if (user == null) {
            return Set.of();
        }
        return permissionDAO.getPermissionNamesByRoleId(user.getRoleId());
    }

    public boolean canAccess(User user, String... permissions) {
        if (user == null || permissions == null || permissions.length == 0) {
            return false;
        }
        for (String perm : permissions) {
            if (hasPermission(user, perm)) {
                return true;
            }
        }
        return false;
    }

    public boolean isStudent(User user) {
        return hasRole(user, "STUDENT");
    }

    public boolean isPlacementExecutive(User user) {
        return hasRole(user, "PLACEMENT_EXECUTIVE");
    }

    public boolean isPlacementCoordinator(User user) {
        return hasRole(user, "PLACEMENT_COORDINATOR");
    }

    public boolean isCommitteeMember(User user) {
        return hasRole(user, "COMMITTEE_MEMBER");
    }

    public boolean isHod(User user) {
        return hasRole(user, "HOD");
    }

    public boolean isConsultant(User user) {
        return hasRole(user, "CONSULTANT");
    }

    public String getDashboardUrl(User user) {
        if (isPlacementExecutive(user)) {
            return "/app/executive/dashboard";
        } else if (isPlacementCoordinator(user)) {
            return "/app/coordinator/dashboard";
        } else if (isHod(user)) {
            return "/app/hod/dashboard";
        } else if (isCommitteeMember(user)) {
            return "/app/committee/dashboard";
        } else if (isConsultant(user)) {
            return "/app/consultant/dashboard";
        } else {
            return "/app/student/dashboard";
        }
    }
}
