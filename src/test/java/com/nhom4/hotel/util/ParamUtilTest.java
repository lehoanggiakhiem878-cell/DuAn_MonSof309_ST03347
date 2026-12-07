package com.nhom4.hotel.util;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Y3 - Unit Test cho ParamUtil (TC_LOGIN_59)")
class ParamUtilTest {

    @Mock
    private HttpServletRequest request;

    @Test
    @DisplayName("TC_LOGIN_59: ParamUtil.getString cắt khoảng trắng và xử lý null")
    void testGetString_TrimAndNull() {
        when(request.getParameter("email")).thenReturn("  admin@hotel.vn  ");
        when(request.getParameter("missing")).thenReturn(null);
        when(request.getParameter("spaces")).thenReturn("     ");

        assertEquals("admin@hotel.vn", ParamUtil.getString(request, "email"));
        assertEquals("", ParamUtil.getString(request, "missing"));
        assertEquals("", ParamUtil.getString(request, "spaces"));
    }

    @Test
    @DisplayName("TC_UTIL_01: ParamUtil.getInt xử lý số hợp lệ, rỗng và sai định dạng")
    void testGetInt() {
        when(request.getParameter("id")).thenReturn(" 42 ");
        when(request.getParameter("empty")).thenReturn("");
        when(request.getParameter("invalid")).thenReturn("abc");

        assertEquals(42, ParamUtil.getInt(request, "id"));
        assertNull(ParamUtil.getInt(request, "empty"));
        assertNull(ParamUtil.getInt(request, "invalid"));
    }

    @Test
    @DisplayName("TC_UTIL_02:ParamUtil.getDecimal và getDate xử lý dữ liệu hợp lệ và sai định dạng")
    void testGetDecimalAndDate() {
        when(request.getParameter("price")).thenReturn("500000.50");
        when(request.getParameter("badPrice")).thenReturn("not-a-number");
        when(request.getParameter("date")).thenReturn("2026-11-25");
        when(request.getParameter("badDate")).thenReturn("25/11/2026");

        assertEquals(new BigDecimal("500000.50"), ParamUtil.getDecimal(request, "price"));
        assertNull(ParamUtil.getDecimal(request, "badPrice"));
        assertEquals(LocalDate.of(2026, 11, 25), ParamUtil.getDate(request, "date"));
        assertNull(ParamUtil.getDate(request, "badDate"));
    }
}
