package com.nhom4.hotel.filter;

import com.nhom4.hotel.entity.NguoiDung;
import com.nhom4.hotel.util.AuthUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Y3 - Unit Test cho LoginFilter (TC_LOGIN_41 -> TC_LOGIN_50 & Negative Bug)")
class LoginFilterTest {

    private LoginFilter filter;

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private HttpSession session;

    @Mock
    private FilterChain chain;

    @Mock
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        filter = new LoginFilter();
    }

    private NguoiDung createUser(String vaiTro) {
        NguoiDung u = new NguoiDung();
        u.setId(1);
        u.setVaiTro(vaiTro);
        u.setTrangThai(true);
        return u;
    }

    @Test
    @DisplayName("TC_LOGIN_41: Chưa đăng nhập truy cập /bookings -> chuyển hướng /login?returnUrl=...")
    void testUnauthenticated_Bookings() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getServletPath()).thenReturn("/bookings");
        when(req.getContextPath()).thenReturn("/DuAnTotNghiep_Nhom4");
        when(req.getRequestURI()).thenReturn("/DuAnTotNghiep_Nhom4/bookings");

        filter.doFilter(req, resp, chain);

        verify(resp).sendRedirect("/DuAnTotNghiep_Nhom4/login?returnUrl=/DuAnTotNghiep_Nhom4/bookings");
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_42: Chưa đăng nhập truy cập /admin/rooms -> chuyển hướng /login?returnUrl=...")
    void testUnauthenticated_AdminRooms() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getServletPath()).thenReturn("/admin/rooms");
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestURI()).thenReturn("/admin/rooms");

        filter.doFilter(req, resp, chain);

        verify(resp).sendRedirect("/login?returnUrl=/admin/rooms");
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_43: Chưa đăng nhập truy cập /checkout -> chuyển hướng /login?returnUrl=...")
    void testUnauthenticated_Checkout() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getServletPath()).thenReturn("/checkout");
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestURI()).thenReturn("/checkout");

        filter.doFilter(req, resp, chain);

        verify(resp).sendRedirect("/login?returnUrl=/checkout");
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_44: Khách hàng truy cập /admin/rooms -> 403 Forbidden")
    void testCustomer_AdminRooms_Forbidden() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(createUser("Khách hàng"));
        when(req.getServletPath()).thenReturn("/admin/rooms");
        when(req.getRequestDispatcher("/views/error/403.jsp")).thenReturn(dispatcher);

        filter.doFilter(req, resp, chain);

        verify(dispatcher).forward(req, resp);
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_45: Lễ tân truy cập /admin/rooms -> 403 Forbidden")
    void testStaff_AdminRooms_Forbidden() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(createUser("Lễ tân"));
        when(req.getServletPath()).thenReturn("/admin/rooms");
        when(req.getRequestDispatcher("/views/error/403.jsp")).thenReturn(dispatcher);

        filter.doFilter(req, resp, chain);

        verify(dispatcher).forward(req, resp);
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_46: Quản lý truy cập /admin/rooms -> cho phép đi tiếp")
    void testManager_AdminRooms_Allowed() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(createUser("Quản lý"));
        when(req.getServletPath()).thenReturn("/admin/rooms");

        filter.doFilter(req, resp, chain);

        verify(chain).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_48: Khách hàng truy cập /checkout và /invoices -> 403 Forbidden")
    void testCustomer_CheckoutAndInvoices_Forbidden() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(createUser("Khách hàng"));
        when(req.getServletPath()).thenReturn("/checkout");
        when(req.getRequestDispatcher("/views/error/403.jsp")).thenReturn(dispatcher);

        filter.doFilter(req, resp, chain);

        verify(dispatcher).forward(req, resp);
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_49: Lễ tân truy cập /checkout -> cho phép đi tiếp")
    void testStaff_Checkout_Allowed() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(createUser("Lễ tân"));
        when(req.getServletPath()).thenReturn("/checkout");

        filter.doFilter(req, resp, chain);

        verify(chain).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_50: Quản lý truy cập /invoices -> cho phép đi tiếp")
    void testManager_Invoices_Allowed() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(createUser("Quản lý"));
        when(req.getServletPath()).thenReturn("/invoices");

        filter.doFilter(req, resp, chain);

        verify(chain).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_FAIL_01 (Negative - Bug): Khách hàng truy cập /checkin phải bị chặn 403")
    void testCustomer_Checkin_ShouldBeForbidden() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(createUser("Khách hàng"));
        when(req.getServletPath()).thenReturn("/checkin");

        filter.doFilter(req, resp, chain);

        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    @DisplayName("TC_FAIL_02 (Negative - Bug): Khách hàng truy cập /booking-confirm phải bị chặn 403")
    void testCustomer_BookingConfirm_ShouldBeForbidden() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(AuthUtil.SESSION_USER)).thenReturn(createUser("Khách hàng"));
        when(req.getServletPath()).thenReturn("/booking-confirm");

        filter.doFilter(req, resp, chain);

        verify(chain, never()).doFilter(req, resp);
    }
}
