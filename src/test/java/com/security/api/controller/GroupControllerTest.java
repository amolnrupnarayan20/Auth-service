package com.security.api.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.security.api.dtos.request.GroupRequest;
import com.security.api.entity.Group;
import com.security.api.security.JWTAuthFilter;
import com.security.api.security.JWTUtil;
import com.security.api.service.GroupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GroupController.class)
@AutoConfigureMockMvc(addFilters = false)
public class GroupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GroupService groupService;
    @MockitoBean
    JWTAuthFilter authFilter;
    @Autowired
    ObjectMapper objectMapper;
    @MockitoBean
    JWTUtil jwtUtil;

    private GroupRequest groupRequest;
    private Group group;

    @BeforeEach
    void setUp() {
        groupRequest = new GroupRequest("Developers", "Tech team");
        group = new Group(1L, "Developers", "Tech team");
    }

    @Test
    void shouldFailToCreateGroup_whenNameIsBlank() throws Exception {
        GroupRequest invalidRequest = new GroupRequest("", "Valid description");

        mockMvc.perform(post("/api/v1/group/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").doesNotExist());
    }

    @Test
    void shouldFailToCreateGroup_whenNameIsTooShort() throws Exception {
        GroupRequest invalidRequest = new GroupRequest("A", "Valid description");

        mockMvc.perform(post("/api/v1/group/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").doesNotExist());
    }

    @Test
    void shouldFailToCreateGroup_whenNameIsUnderscoresOnly() throws Exception {
        GroupRequest invalidRequest = new GroupRequest("___", "Valid description");

        mockMvc.perform(post("/api/v1/group/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFailToCreateGroup_whenDescriptionIsBlank() throws Exception {
        GroupRequest invalidRequest = new GroupRequest("ValidName", "  ");

        mockMvc.perform(post("/api/v1/group/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
    @Test
    void shouldCreateGroup_withValidInput() throws Exception {
        GroupRequest validRequest = new GroupRequest("Team_Alpha", "Leading tech group");

        // Use thenReturn instead of doNothing
        when(groupService.createGroup(any(GroupRequest.class))).thenReturn(null);

        mockMvc.perform(post("/api/v1/group/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Group saved successfully!"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }
    @Test
    void shouldReturnAllGroups() throws Exception {
        List<Group> groups = List.of(
                new Group(1L, "Dev Team", "Backend"),
                new Group(2L, "QA Team", "Testing")
        );
        when(groupService.getAllGroup()).thenReturn(groups);

        mockMvc.perform(get("/api/v1/group/get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(groups.size()))
                .andExpect(jsonPath("$[0].name").value("Dev Team"));
    }
    @Test
    void shouldReturnGroupById() throws Exception {
        when(groupService.getGroupById(1L)).thenReturn(group);

        mockMvc.perform(get("/api/v1/group/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Developers"))
                .andExpect(jsonPath("$.description").value("Tech team"));
    }
    @Test
    void shouldDeleteGroupById() throws Exception {
        doNothing().when(groupService).deleteGroup(1L);

        mockMvc.perform(delete("/api/v1/group/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Group deleted successfully!"));
    }
    @Test
    void shouldUpdateGroupById() throws Exception {
        Group updatedGroup = new Group(1L, groupRequest.name(), groupRequest.description());

        when(groupService.updateGroup(eq(1L), any(GroupRequest.class))).thenReturn(updatedGroup);

        mockMvc.perform(put("/api/v1/group/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(groupRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Group updated successfully!"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }







}
