package com.security.api.service;

import com.security.api.dtos.request.GroupRequest;
import com.security.api.entity.Group;

import java.util.List;

public interface GroupService {
    Group createGroup(GroupRequest request);
    List<Group> getAllGroup();
    Group getGroupById(long id);
    Group updateGroup(long id, GroupRequest request);
    void deleteGroup(long id);
}
