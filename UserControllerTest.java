package com.myproject.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myproject.entity.User;
import com.myproject.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private void setupMockMvc() {
        if (mockMvc == null) {
            mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        }
    }

    @Test
    void testRegisterUser() throws Exception {
        setupMockMvc();

        User user = new User("John Doe", "john@example.com", "password", "1234567890", "USER");

        // Return JWT token for registration
        Mockito.when(userService.register(any(User.class))).thenReturn("mocked-jwt-token");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("mocked-jwt-token")); // match JWT field
    }

    @Test
    void testLogin() throws Exception {
        setupMockMvc();

        User loginUser = new User();
        loginUser.setEmail("john@example.com");
        loginUser.setPassword("password");

        Mockito.when(userService.login(any(User.class))).thenReturn("mocked-jwt-token");

        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked-jwt-token"));
    }

    @Test
    void testGetUserById() throws Exception {
        setupMockMvc();

        User user = new User("John Doe", "john@example.com", "password", "1234567890", "USER");
        user.setId(1L);

        Mockito.when(userService.findById(1L)).thenReturn(user);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.fullName").value("John Doe"));
    }

    @Test
    void testUpdateUser() throws Exception {
        setupMockMvc();

        User updatedUser = new User("John Updated", "john@example.com", "password", "1234567890", "ADMIN");
        updatedUser.setId(1L);

        Mockito.when(userService.updateUser(eq(1L), any(User.class))).thenReturn(updatedUser);

        mockMvc.perform(put("/api/users/update/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("John Updated"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void testDeleteUser() throws Exception {
        setupMockMvc();

        Mockito.doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/delete/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("User deleted successfully"));
    }

    @Test
    void testGetAllUsers() throws Exception {
        setupMockMvc();

        User user1 = new User("John Doe", "john@example.com", "password", "1234567890", "USER");
        user1.setId(1L);
        User user2 = new User("Jane Smith", "jane@example.com", "password", "9876543210", "ADMIN");
        user2.setId(2L);

        List<User> users = Arrays.asList(user1, user2);
        Mockito.when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L));
    }
}
