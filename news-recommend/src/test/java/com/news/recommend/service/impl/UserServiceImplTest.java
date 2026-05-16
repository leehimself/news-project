package com.news.recommend.service.impl;

import com.news.recommend.exception.BusinessException;
import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.mapper.UserMapper;
import com.news.recommend.pojo.User;
import com.news.recommend.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("$2a$10$hashedpasswordhere");
        testUser.setStatus(1);
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setPassword("password123");

        when(jwtUtil.encryptPassword("password123")).thenReturn("$2a$10$encrypted");
        doNothing().when(userMapper).insert(any(User.class));

        assertDoesNotThrow(() -> userService.register(newUser));
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void shouldThrowWhenUsernameAlreadyExists() {
        User newUser = new User();
        newUser.setUsername("existingUser");
        newUser.setPassword("password123");

        when(jwtUtil.encryptPassword("password123")).thenReturn("$2a$10$encrypted");
        doThrow(new DuplicateKeyException("Duplicate entry")).when(userMapper).insert(any(User.class));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.register(newUser));
        assertEquals("用户名已存在", ex.getMessage());
    }

    @Test
    void shouldLoginSuccessfully() {
        when(userMapper.findByUsername("testuser")).thenReturn(testUser);
        when(jwtUtil.checkPassword("password123", testUser.getPassword())).thenReturn(true);

        User result = userService.login("testuser", "password123");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void shouldThrowOnWrongPassword() {
        when(userMapper.findByUsername("testuser")).thenReturn(testUser);
        when(jwtUtil.checkPassword("wrong", testUser.getPassword())).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.login("testuser", "wrong"));
        assertEquals("用户名或密码错误", ex.getMessage());
    }

    @Test
    void shouldThrowOnNonexistentUser() {
        when(userMapper.findByUsername("nobody")).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.login("nobody", "any"));
        assertEquals("用户名或密码错误", ex.getMessage());
    }

    @Test
    void shouldThrowWhenAccountDisabled() {
        testUser.setStatus(0);
        when(userMapper.findByUsername("testuser")).thenReturn(testUser);
        when(jwtUtil.checkPassword("password123", testUser.getPassword())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.login("testuser", "password123"));
        assertEquals("账号已被禁用", ex.getMessage());
    }

    @Test
    void shouldFindUserById() {
        when(userMapper.findById(1L)).thenReturn(testUser);

        User result = userService.findById(1L);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void shouldFindAllUsers() {
        when(userMapper.findAll()).thenReturn(java.util.List.of(testUser));

        var users = userService.findAll();

        assertFalse(users.isEmpty());
        assertEquals(1, users.size());
    }

    @Test
    void shouldUpdatePasswordSuccessfully() {
        when(userMapper.findById(1L)).thenReturn(testUser);
        when(jwtUtil.checkPassword("oldPass", testUser.getPassword())).thenReturn(true);
        when(jwtUtil.encryptPassword("newPass")).thenReturn("$2a$10$newhash");

        assertDoesNotThrow(() -> userService.updatePassword(1L, "oldPass", "newPass"));
        verify(userMapper).updatePassword(1L, "$2a$10$newhash");
    }

    @Test
    void shouldThrowOnWrongOldPassword() {
        when(userMapper.findById(1L)).thenReturn(testUser);
        when(jwtUtil.checkPassword("wrongOld", testUser.getPassword())).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.updatePassword(1L, "wrongOld", "newPass"));
        assertEquals("原密码错误", ex.getMessage());
    }

    @Test
    void shouldDeleteUser() {
        doNothing().when(userMapper).deleteById(1L);

        assertDoesNotThrow(() -> userService.deleteUser(1L));
        verify(userMapper).deleteById(1L);
    }
}
