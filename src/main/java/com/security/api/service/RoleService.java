package com.security.api.service;

import com.security.api.dtos.request.RoleRequest;
import com.security.api.dtos.response.RoleResponse;
import com.security.api.entity.Role;
import java.util.List;

public interface RoleService {

    Role createRole(RoleRequest request);
    List<RoleResponse> getAllRole();
    Role getRoleById(long id);
    Role updateRole(long id, RoleRequest request);
    void deleteRole(long id);

}
