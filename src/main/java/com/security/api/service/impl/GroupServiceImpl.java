package com.security.api.service.impl;


import com.security.api.common.constants.ControllerConstants;
import com.security.api.common.constants.RoleConstants;
import com.security.api.common.constants.ServiceConstants;
import com.security.api.common.exception.DuplicateUserException;
import com.security.api.dtos.request.GroupRequest;
import com.security.api.entity.Group;
import com.security.api.repository.GroupRepository;
import com.security.api.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GroupServiceImpl implements GroupService {

    @Autowired
    private GroupRepository groupRepository;

    @Override
    public Group createGroup(GroupRequest request) {
        String currentRole = getCurrentRole();
        if (RoleConstants.isSuperAdmin(currentRole)) {
            Optional<Group> opt = groupRepository.findByName(request.name());
            if (opt.isPresent()) {
                throw new DuplicateUserException(ServiceConstants.GROUP_ALREADY_PRESENT);
            }
            Group group = new Group();
            group.setName(request.name());
            group.setDescription(request.description());
            return groupRepository.save(group);
        } else {
            throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
        }
    }

    @Override
    public List<Group> getAllGroup() {
        List<Group> allGroups = groupRepository.findAll();
        return allGroups.stream().sorted(Comparator.comparing(Group :: getName, Comparator.nullsLast(String::compareToIgnoreCase))).collect(Collectors.toList());
    }

    @Override
    public Group getGroupById(long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(ServiceConstants.GROUP_NOT_FOUND_WITH_ID + id));
    }

    @Override
    public Group updateGroup(long id, GroupRequest request) {
        String currentRole = getCurrentRole();
        if (RoleConstants.isSuperAdmin(currentRole)) {
            Group group = groupRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException(ServiceConstants.GROUP_NOT_FOUND_WITH_ID + id));

            group.setName(request.name());
            group.setDescription(request.description());

            return groupRepository.save(group);
        } else {
            throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
        }
    }

    @Override
    public void deleteGroup(long id) {
        String currentRole = getCurrentRole();
        if (RoleConstants.isSuperAdmin(currentRole)) {
            if (!groupRepository.existsById(id)) {
                throw new RuntimeException(ServiceConstants.GROUP_NOT_FOUND_CANNOT_DELETE + id);
            }
            groupRepository.deleteById(id);
        } else {
            throw new AccessDeniedException(ControllerConstants.ACCESS_DENIED);
        }
    }

    public static String getCurrentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentRole = auth.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse(ServiceConstants.ROLE_NO_ROLE);
        return currentRole;
    }
}

