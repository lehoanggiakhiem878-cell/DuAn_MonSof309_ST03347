package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.NguoiDungDAO;
import com.nhom4.hotel.entity.NguoiDung;
import com.nhom4.hotel.util.AuthUtil;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Y3 - Unit Test cho AuthServlet (Đăng nhập & Đăng ký)")
class AuthServletTest {

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    private NguoiDung createUser(String email, String hoTen, String vaiTro) {
        NguoiDung u = new NguoiDung();
        u.setId(1);
        u.setEmail(email);
        u.setHoTen(hoTen);
        u.setVaiTro(vaiTro);
        u.setTrangThai(true);
        return u;
    }

    private static class StubNguoiDungDAO extends NguoiDungDAO {
        private final NguoiDung result;
        String lastEmail;
        String lastPassword;
        boolean insertCalled = false;

        StubNguoiDungDAO(NguoiDung result) {
            this.result = result;
        }

        @Override
        public NguoiDung authenticate(String email, String password) {
            this.lastEmail = email;
            this.lastPassword = password;
            return result;
        }

        @Override
        public NguoiDung findByEmail(String email) {
            return null;
        }

        @Override
        public void insertCustomer(NguoiDung user) {
            this.insertCalled = true;
        }
    }

    @Test
    @DisplayName("TC_LOGIN_01: GET /login chuyển tiếp tới /views/auth/login.jsp")
    void testDoGet_LoginPage() throws Exception {
        AuthServlet servlet = new AuthServlet(new StubNguoiDungDAO(null));
        when(req.getServletPath()).thenReturn("/login");
        when(req.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_05 & TC_LOGIN_34: Đăng nhập thành công - vai trò Quản lý và lưu session")
    void testLoginSuccess_Manager() throws Exception {
        NguoiDung admin = createUser("admin@hotel.vn", "Quản lý", "Quản lý");
        AuthServlet servlet = new AuthServlet(new StubNguoiDungDAO(admin));
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("admin@hotel.vn");
        when(req.getParameter("password")).thenReturn("123456");
        when(req.getSession()).thenReturn(session);
        when(req.getContextPath()).thenReturn("/DuAnTotNghiep_Nhom4");

        servlet.doPost(req, resp);

        verify(session).setAttribute(AuthUtil.SESSION_USER, admin);
        verify(resp).sendRedirect("/DuAnTotNghiep_Nhom4/home");
    }

    @Test
    @DisplayName("TC_LOGIN_06: Đăng nhập thành công - vai trò Lễ tân")
    void testLoginSuccess_Staff() throws Exception {
        NguoiDung staff = createUser("letan1@hotel.vn", "Lễ tân 1", "Lễ tân");
        AuthServlet servlet = new AuthServlet(new StubNguoiDungDAO(staff));
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("letan1@hotel.vn");
        when(req.getParameter("password")).thenReturn("123456");
        when(req.getSession()).thenReturn(session);
        when(req.getContextPath()).thenReturn("");

        servlet.doPost(req, resp);

        verify(session).setAttribute(AuthUtil.SESSION_USER, staff);
        verify(resp).sendRedirect("/home");
    }

    @Test
    @DisplayName("TC_LOGIN_07: Đăng nhập thành công - vai trò Khách hàng")
    void testLoginSuccess_Customer() throws Exception {
        NguoiDung customer = createUser("an@gmail.com", "Nguyễn Văn An", "Khách hàng");
        AuthServlet servlet = new AuthServlet(new StubNguoiDungDAO(customer));
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("an@gmail.com");
        when(req.getParameter("password")).thenReturn("123456");
        when(req.getSession()).thenReturn(session);
        when(req.getContextPath()).thenReturn("");

        servlet.doPost(req, resp);

        verify(session).setAttribute(AuthUtil.SESSION_USER, customer);
        verify(resp).sendRedirect("/home");
    }

    @Test
    @DisplayName("TC_LOGIN_09 & TC_LOGIN_10: Email và mật khẩu có khoảng trắng đầu/cuối được trim")
    void testLoginSuccess_TrimsEmailAndPassword() throws Exception {
        NguoiDung admin = createUser("admin@hotel.vn", "Quản lý", "Quản lý");
        StubNguoiDungDAO stubDao = new StubNguoiDungDAO(admin);
        AuthServlet servlet = new AuthServlet(stubDao);
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("  admin@hotel.vn  ");
        when(req.getParameter("password")).thenReturn("  123456  ");
        when(req.getSession()).thenReturn(session);
        when(req.getContextPath()).thenReturn("");

        servlet.doPost(req, resp);

        assertEquals("admin@hotel.vn", stubDao.lastEmail);
        assertEquals("123456", stubDao.lastPassword);
        verify(session).setAttribute(AuthUtil.SESSION_USER, admin);
        verify(resp).sendRedirect("/home");
    }

    @Test
    @DisplayName("TC_LOGIN_12, TC_LOGIN_13, TC_LOGIN_35: Sai thông tin đăng nhập -> báo lỗi, không tạo session")
    void testLoginFail_InvalidCredentials() throws Exception {
        AuthServlet servlet = new AuthServlet(new StubNguoiDungDAO(null));
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("admin@hotel.vn");
        when(req.getParameter("password")).thenReturn("sai_mat_khau");
        when(req.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Email hoặc mật khẩu không đúng.");
        verify(dispatcher).forward(req, resp);
        verify(req, never()).getSession();
    }

    @Test
    @DisplayName("TC_LOGIN_16: Tài khoản bị vô hiệu hóa (DAO trả về null) -> báo lỗi")
    void testLoginFail_DisabledAccount() throws Exception {
        AuthServlet servlet = new AuthServlet(new StubNguoiDungDAO(null));
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("locked@hotel.vn");
        when(req.getParameter("password")).thenReturn("123456");
        when(req.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Email hoặc mật khẩu không đúng.");
        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_23 & TC_LOGIN_24: Thiếu tham số (null/rỗng) không gây NullPointerException")
    void testLoginFail_NullOrEmptyParameters() throws Exception {
        StubNguoiDungDAO stubDao = new StubNguoiDungDAO(null);
        AuthServlet servlet = new AuthServlet(stubDao);
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn(null);
        when(req.getParameter("password")).thenReturn(null);
        when(req.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        assertEquals("", stubDao.lastEmail);
        assertEquals("", stubDao.lastPassword);
        verify(req).setAttribute("error", "Email hoặc mật khẩu không đúng.");
        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_25: Mật khẩu chỉ gồm khoảng trắng -> trim thành rỗng và báo lỗi")
    void testLoginFail_WhitespacePassword() throws Exception {
        StubNguoiDungDAO stubDao = new StubNguoiDungDAO(null);
        AuthServlet servlet = new AuthServlet(stubDao);
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("admin@hotel.vn");
        when(req.getParameter("password")).thenReturn("     ");
        when(req.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        assertEquals("admin@hotel.vn", stubDao.lastEmail);
        assertEquals("", stubDao.lastPassword);
        verify(req).setAttribute("error", "Email hoặc mật khẩu không đúng.");
        verify(dispatcher).forward(req, resp);
    }

    @Test
    @DisplayName("TC_LOGIN_30: SQL Injection ở ô mật khẩu không vượt qua đăng nhập")
    void testLoginFail_SqlInjectionPassword() throws Exception {
        AuthServlet servlet = new AuthServlet(new StubNguoiDungDAO(null));
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("admin@hotel.vn");
        when(req.getParameter("password")).thenReturn("' OR '1'='1");
        when(req.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Email hoặc mật khẩu không đúng.");
        verify(dispatcher).forward(req, resp);
        verify(req, never()).getSession();
    }

    @Test
    @DisplayName("TC_FAIL_03 (Bug BR-L15): Đăng nhập có returnUrl phải chuyển về đúng returnUrl")
    void testLoginSuccess_ShouldRedirectToReturnUrl() throws Exception {
        NguoiDung customer = createUser("an@gmail.com", "Nguyễn Văn An", "Khách hàng");
        AuthServlet servlet = new AuthServlet(new StubNguoiDungDAO(customer));
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("an@gmail.com");
        when(req.getParameter("password")).thenReturn("123456");
        lenient().when(req.getParameter("returnUrl")).thenReturn("/DuAnTotNghiep_Nhom4/bookings");
        when(req.getSession()).thenReturn(session);
        when(req.getContextPath()).thenReturn("/DuAnTotNghiep_Nhom4");

        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/DuAnTotNghiep_Nhom4/bookings");
    }

    @Test
    @DisplayName("TC_FAIL_04 (Negative - Bug): Đăng ký với dữ liệu rỗng không được lưu vào DB")
    void testRegisterFail_EmptyFields_ShouldNotInsert() throws Exception {
        StubNguoiDungDAO stubDao = new StubNguoiDungDAO(null);
        AuthServlet servlet = new AuthServlet(stubDao);
        when(req.getServletPath()).thenReturn("/register");
        when(req.getParameter("hoTen")).thenReturn("");
        when(req.getParameter("email")).thenReturn("");
        when(req.getParameter("password")).thenReturn("");
        when(req.getParameter("phone")).thenReturn("");
        when(req.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        assertFalse(stubDao.insertCalled, "BUG: AuthServlet.register() không kiểm tra dữ liệu rỗng, vẫn lưu vào DB!");
    }

    @Test
    @DisplayName("TC_FAIL_05 (Negative - Bug): Đăng ký với email sai định dạng không được lưu vào DB")
    void testRegisterFail_InvalidEmailFormat_ShouldNotInsert() throws Exception {
        StubNguoiDungDAO stubDao = new StubNguoiDungDAO(null);
        AuthServlet servlet = new AuthServlet(stubDao);
        when(req.getServletPath()).thenReturn("/register");
        when(req.getParameter("hoTen")).thenReturn("Nguyen Van Test");
        when(req.getParameter("email")).thenReturn("email-khong-hop-le");
        when(req.getParameter("password")).thenReturn("123456");
        when(req.getParameter("phone")).thenReturn("0909123456");
        when(req.getRequestDispatcher("/views/auth/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        assertFalse(stubDao.insertCalled, "BUG: AuthServlet.register() không kiểm tra định dạng email ở backend!");
    }
}
