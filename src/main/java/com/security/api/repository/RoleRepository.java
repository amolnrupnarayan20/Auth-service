package com.security.api.repository;

import com.security.api.entity.Group;
import com.security.api.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    List<Role> findByGroup(Group group);
    Optional<Role> findByName(String name);
    Optional<Role> findByNameAndGroup(String name, Group group);
}
