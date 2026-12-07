package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.dao.NguoiDungDAO;
import com.nhom4.hotel.entity.NguoiDung;
import com.nhom4.hotel.util.AuthUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/profile"})
public class ProfileServlet extends HttpServlet {

    private final NguoiDungDAO nguoiDungDAO = new NguoiDungDAO();
    private final DatPhongDAO datPhongDAO = new DatPhongDAO();

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        NguoiDung sessionUser = AuthUtil.getUser(req.getSession(false));

        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        NguoiDung user = nguoiDungDAO.findById(sessionUser.getId());

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/logout");
            return;
        }

        req.setAttribute("user", user);

        if ("Khách hàng".equals(user.getVaiTro())) {
            req.setAttribute(
                    "soDatPhong",
                    datPhongDAO.findByKhachHang(user.getId()).size()
            );
        }

        req.getRequestDispatcher("/views/profile.jsp")
           .forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        NguoiDung sessionUser = AuthUtil.getUser(req.getSession(false));

        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String hoTen = req.getParameter("hoTen");
        String soDienThoai = req.getParameter("soDienThoai");

        if (hoTen != null) {
            hoTen = hoTen.trim();
        }

        if (soDienThoai != null) {
            soDienThoai = soDienThoai.trim();
        }

        if (hoTen == null || hoTen.isEmpty()) {
            resp.sendRedirect(
                    req.getContextPath()
                    + "/profile?error=emptyName"
            );
            return;
        }

        if (soDienThoai != null
                && !soDienThoai.isEmpty()
                && !soDienThoai.matches("0\\d{9}")) {

            resp.sendRedirect(
                    req.getContextPath()
                    + "/profile?error=phone"
            );
            return;
        }

        boolean success = nguoiDungDAO.updateProfile(
                sessionUser.getId(),
                hoTen,
                soDienThoai
        );

        if (success) {

            // Cập nhật lại dữ liệu trong session
            NguoiDung updatedUser =
                    nguoiDungDAO.findById(sessionUser.getId());

            req.getSession().setAttribute(
                    "authUser",
                    updatedUser
            );

            resp.sendRedirect(
                    req.getContextPath()
                    + "/profile?success=true"
            );

        } else {

            resp.sendRedirect(
                    req.getContextPath()
                    + "/profile?error=update"
            );
        }
    }
}