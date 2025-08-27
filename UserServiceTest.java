package com.myproject.service;

import com.myproject.entity.User;
import com.myproject.exception.InvalidCredentialsException;
import com.myproject.exception.UserNotFoundException;
import com.myproject.repository.UserRepository;
import com.myproject.security.JwtUtil;
import com.myproject.security.UserDetailsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User("John Doe", "john@example.com", "Pass@123", "1234567890", "USER");
        sampleUser.setFullName("John Doe");
    }

    @Test
    void testRegisterUser_Success() {
        // Mock encoding and saving
        when(passwordEncoder.encode(sampleUser.getPassword())).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        // Mock token generation
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetailsService.loadUserByUsername(sampleUser.getEmail())).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("jwt-token");

        // Call register
        String token = userService.register(sampleUser);

        assertNotNull(token);
        assertEquals("jwt-token", token);

        // Verify encode was called with the actual password
        verify(passwordEncoder, times(1)).encode("Pass@123");
        verify(userRepository, times(1)).save(sampleUser);
        verify(jwtUtil, times(1)).generateToken(userDetails);
    }


    @Test
    void testLogin_Success() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetailsService.loadUserByUsername(sampleUser.getEmail())).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("jwt-token");

        String token = userService.login(sampleUser);

        assertEquals("jwt-token", token);
    }

    @Test
    void testLogin_InvalidCredentials() {
        doThrow(new BadCredentialsException("Bad creds"))
                .when(authenticationManager)
                .authenticate(any());

        assertThrows(InvalidCredentialsException.class, () -> userService.login(sampleUser));
    }

    @Test
    void testFindById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        User result = userService.findById(1L);

        assertEquals("john@example.com", result.getEmail());
    }

    @Test
    void testFindById_NotFound() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findById(2L));
    }

    @Test
    void testUpdateUser_Success() {
        User updatedUser = new User("Jane Doe", "jane@example.com", "NewPass@123", "0987654321", "ADMIN");
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        User result = userService.updateUser(1L, updatedUser);

        assertEquals("Jane Doe", result.getFullName());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testUpdateUser_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.updateUser(1L, sampleUser));
    }

    @Test
    void testDeleteUser_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteUser_NotFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(1L));
    }

    @Test
    void testGetAllUsers() {
        List<User> users = Arrays.asList(sampleUser, sampleUser);
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        verify(userRepository, times(1)).findAll();
    }
}
