package com.nhom4.hotel.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Y3 - Unit Test cho LogoutServlet (TC_LOGIN_39)")
class LogoutServletTest {

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private HttpSession session;

    @Test
    @DisplayName("TC_LOGIN_39: GET /logout hủy session và chuyển hướng về /home")
    void testDoGet_InvalidateSessionAndRedirectHome() throws Exception {
        LogoutServlet servlet = new LogoutServlet();
        when(req.getSession()).thenReturn(session);
        when(req.getContextPath()).thenReturn("/DuAnTotNghiep_Nhom4");

        servlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/DuAnTotNghiep_Nhom4/home");
    }
}
