// RoleMapper.java
package com.food.delivery.user.user;

import com.food.delivery.user.dto.RoleDto;
import com.food.delivery.user.model.Role;

public class RoleMapper {
    public static RoleDto toDto(Role role) {
        if (role == null) return null;
        return new RoleDto(role.getId(), role.getName());
    }
}