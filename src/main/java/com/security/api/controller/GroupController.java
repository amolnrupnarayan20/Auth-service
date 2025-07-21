package com.security.api.controller;

import com.security.api.common.constants.ControllerConstants;
import com.security.api.dtos.request.GroupRequest;
import com.security.api.dtos.response.ApiResponse;
import com.security.api.entity.Group;
import com.security.api.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/group")
public class GroupController {
    @Autowired
    private GroupService groupService;

    // Create new Group
    @PostMapping("/save")
    public ResponseEntity<?> saveGroup(@Valid @RequestBody GroupRequest request) {
        groupService.createGroup(request);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.GROUP_SAVED_SUCCESS, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update Group
    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateGroup(@PathVariable long id, @Valid @RequestBody GroupRequest request) {
        groupService.updateGroup(id, request);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.GROUP_UPDATED_SUCCESS, null);
        return ResponseEntity.ok(response);
    }

    // Read all Groups
    @GetMapping("/get")
    public ResponseEntity<List<Group>> getAllGroups() {
        return ResponseEntity.ok(groupService.getAllGroup());
    }

    // Read single Group
    @GetMapping("/get/{id}")
    public ResponseEntity<Group> getGroupById(@PathVariable long id) {
        return ResponseEntity.ok(groupService.getGroupById(id));
    }

    // Delete Group
    @DeleteMapping("delete/{id}")
    public ResponseEntity<ApiResponse> deleteGroup(@PathVariable long id) {
        groupService.deleteGroup(id);
        ApiResponse<Void> response = new ApiResponse<>(true,
                ControllerConstants.GROUP_DELETED_SUCCESS, null);
        return ResponseEntity.ok(response);
    }
}
