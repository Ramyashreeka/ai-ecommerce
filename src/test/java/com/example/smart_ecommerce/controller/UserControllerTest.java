package com.example.smart_ecommerce.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.example.smart_ecommerce.entity.User;
import com.example.smart_ecommerce.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private UserRepository userRepository;
    private Long userId;
    
    @Test
    void getAllUsers_ShouldReturnUsers() throws Exception {
        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }
    
    @BeforeEach
    void setUp() {
        User user = new User();
        user.setName("Test User");
        user.setEmail("testuser@gmail.com");
        user.setPassword("test123");

        User savedUser = userRepository.save(user);
        userId = savedUser.getId();
    }
    
    @Test
    void getUserById_ShouldReturnUser() throws Exception {
        mockMvc.perform(get("/api/users/" + userId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(userId))
            .andExpect(jsonPath("$.name").value("Test User"))
            .andExpect(jsonPath("$.email").value("testuser@gmail.com"));
    }
    
    @Test
    void createUser_ShouldCreateUser() throws Exception {
        String requestBody = """
                {
                    "name": "New Test User",
                    "email": "newuser@gmail.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.name").value("New Test User"))
            .andExpect(jsonPath("$.email").value("newuser@gmail.com"));
    }
    
    @Test
    void updateUser_ShouldUpdateUser() throws Exception {
        String requestBody = """
                {
                    "name": "Updated Test User",
                    "email": "updateduser@gmail.com",
                    "password": "updated123"
                }
                """;

        mockMvc.perform(put("/api/users/" + userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(userId))
            .andExpect(jsonPath("$.name").value("Updated Test User"))
            .andExpect(jsonPath("$.email").value("updateduser@gmail.com"));
    }
    @Test
    void deleteUser_ShouldDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/users/" + userId))
            .andExpect(status().isNoContent());
    }
    
    

}