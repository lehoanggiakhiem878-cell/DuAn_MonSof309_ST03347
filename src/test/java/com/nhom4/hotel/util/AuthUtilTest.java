package com.nhom4.hotel.util;

import com.nhom4.hotel.entity.NguoiDung;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Y3 - Unit Test cho AuthUtil (TC_LOGIN_53 -> TC_LOGIN_58)")
class AuthUtilTest {

    @Mock
    private HttpSession session;

    private NguoiDung createUser(String vaiTro) {
        NguoiDung u = new NguoiDung();
        u.setId(1);
        u.setHoTen("Test User");
        u.setEmail("test@hotel.vn");
        u.setVaiTro(vaiTro);
        u.setTrangThai(true);
        return u;
    }

    @Test
    @DisplayName("TC_LOGIN_53: AuthUtil.getUser trả về null và isLogged=false khi session null")
    void testGetUser_SessionNull() {
        assertNull(AuthUtil.getUser(null));
        assertFalse(AuthUtil.isLogged(null));
    }

    @Test
    @DisplayName("TC_LOGIN_54: AuthUtil.getUser trả về null khi session chưa có authUser")
    void testGetUser_NoAuthUserAttribute() {
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(null);

        assertNull(AuthUtil.getUser(session));
        assertFalse(AuthUtil.isLogged(session));
    }

    @Test
    @DisplayName("TC_LOGIN_55: AuthUtil.getUser trả về null khi attribute authUser sai kiểu")
    void testGetUser_WrongAttributeType() {
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn("invalid_object");

        assertNull(AuthUtil.getUser(session));
        assertFalse(AuthUtil.isLogged(session));
    }

    @Test
    @DisplayName("TC_LOGIN_56: AuthUtil.getUser và isLogged hoạt động đúng với người dùng hợp lệ")
    void testGetUserAndIsLogged_ValidUser() {
        NguoiDung admin = createUser("Quản lý");
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(admin);

        NguoiDung result = AuthUtil.getUser(session);
        assertNotNull(result);
        assertEquals("test@hotel.vn", result.getEmail());
        assertTrue(AuthUtil.isLogged(session));
    }

    @Test
    @DisplayName("TC_LOGIN_57: AuthUtil.isManager kiểm tra đúng theo vai trò")
    void testIsManager_ByRole() {
        assertTrue(AuthUtil.isManager(createUser("Quản lý")));
        assertFalse(AuthUtil.isManager(createUser("Lễ tân")));
        assertFalse(AuthUtil.isManager(createUser("Khách hàng")));
        assertFalse(AuthUtil.isManager(null));
    }

    @Test
    @DisplayName("TC_LOGIN_58: AuthUtil.isStaff kiểm tra đúng theo vai trò")
    void testIsStaff_ByRole() {
        assertTrue(AuthUtil.isStaff(createUser("Quản lý")));
        assertTrue(AuthUtil.isStaff(createUser("Lễ tân")));
        assertFalse(AuthUtil.isStaff(createUser("Khách hàng")));
        assertFalse(AuthUtil.isStaff(null));
    }
}
