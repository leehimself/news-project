package com.news.recommend.service.impl;

import com.news.recommend.mapper.AdminMapper;
import com.news.recommend.pojo.Admin;
import com.news.recommend.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private AdminMapper adminMapper;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AdminServiceImpl adminService;

    private Admin testAdmin;

    @BeforeEach
    void setUp() {
        testAdmin = new Admin();
        testAdmin.setId(1L);
        testAdmin.setUsername("admin");
        testAdmin.setPassword("$2a$10$hashedpassword");
        testAdmin.setStatus(1);
        testAdmin.setRole(1);
    }

    @Test
    void shouldLoginSuccessfully() {
        when(adminMapper.findByUsername("admin")).thenReturn(testAdmin);
        when(jwtUtil.checkPassword("password123", testAdmin.getPassword())).thenReturn(true);

        Admin result = adminService.login("admin", "password123", "127.0.0.1");

        assertNotNull(result);
        assertEquals("admin", result.getUsername());
        verify(adminMapper).updateLastLogin(eq(1L), any(), eq("127.0.0.1"));
    }

    @Test
    void shouldNotRevealUserExistsOnWrongUsername() {
        when(adminMapper.findByUsername("nobody")).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> adminService.login("nobody", "any", "127.0.0.1"));
        assertEquals("用户名或密码错误", ex.getMessage());
    }

    @Test
    void shouldNotRevealUserExistsOnWrongPassword() {
        when(adminMapper.findByUsername("admin")).thenReturn(testAdmin);
        when(jwtUtil.checkPassword("wrong", testAdmin.getPassword())).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> adminService.login("admin", "wrong", "127.0.0.1"));
        assertEquals("用户名或密码错误", ex.getMessage());
    }

    @Test
    void shouldThrowWhenAccountDisabled() {
        testAdmin.setStatus(0);
        when(adminMapper.findByUsername("admin")).thenReturn(testAdmin);
        when(jwtUtil.checkPassword("password123", testAdmin.getPassword())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> adminService.login("admin", "password123", "127.0.0.1"));
        assertEquals("账号已被禁用", ex.getMessage());
    }

    @Test
    void shouldUpdatePasswordSuccessfully() {
        when(adminMapper.findById(1L)).thenReturn(testAdmin);
        when(jwtUtil.checkPassword("oldPass", testAdmin.getPassword())).thenReturn(true);
        when(jwtUtil.encryptPassword("newPass")).thenReturn("$2a$10$newhash");

        assertDoesNotThrow(() -> adminService.updatePassword(1L, "oldPass", "newPass"));
        verify(adminMapper).updatePassword(1L, "$2a$10$newhash");
    }

    @Test
    void shouldUpdateStatus() {
        assertDoesNotThrow(() -> adminService.updateStatus(1L, 0));
        verify(adminMapper).updateStatus(1L, 0);
    }
}
