package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.dao.DichVuDAO;
import com.nhom4.hotel.dao.SuDungDichVuDAO;
import com.nhom4.hotel.entity.DatPhong;
import com.nhom4.hotel.entity.DichVu;
import com.nhom4.hotel.entity.NguoiDung;
import com.nhom4.hotel.entity.SuDungDichVu;
import com.nhom4.hotel.util.AuthUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet(name = "DichVuServlet", urlPatterns = {"/dich-vu"})
public class DichVuServlet extends HttpServlet {
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private final SuDungDichVuDAO suDungDichVuDAO = new SuDungDichVuDAO();
    private final DatPhongDAO datPhongDAO = new DatPhongDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        NguoiDung user = AuthUtil.getUser(request.getSession(false));

        // Ai cũng được xem danh sách dịch vụ
        List<DichVu> listDV = dichVuDAO.getAllDichVu();
        request.setAttribute("listDV", listDV);

        // Chỉ người đã đăng nhập mới lấy danh sách phòng đã đặt
        if (user != null) {
            List<DatPhong> bookings = datPhongDAO
                    .findByKhachHang(user.getId())
                    .stream()
                    .filter(b ->
                            "Đã xác nhận".equals(b.getTrangThai())
                            || "Đã nhận phòng".equals(b.getTrangThai()))
                    .collect(Collectors.toList());

            request.setAttribute("bookings", bookings);
        }

        request.getRequestDispatcher("/views/services/list.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        NguoiDung user = AuthUtil.getUser(request.getSession(false));
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int maDatPhong = Integer.parseInt(request.getParameter("datPhongId"));
            int maDV = Integer.parseInt(request.getParameter("dichVuId"));
            int soLuong = Integer.parseInt(request.getParameter("soLuong"));

            DatPhong booking = datPhongDAO.findById(maDatPhong);
            DichVu dv = dichVuDAO.getDichVuById(maDV);

            if (booking == null || booking.getKhachHangId() != user.getId()) {
                response.sendRedirect(request.getContextPath() + "/dich-vu?error=booking");
                return;
            }
            if (!("Đã xác nhận".equals(booking.getTrangThai()) || "Đã nhận phòng".equals(booking.getTrangThai()))) {
                response.sendRedirect(request.getContextPath() + "/dich-vu?error=status");
                return;
            }
            if (dv == null || soLuong < 1 || soLuong > dv.getGioiHanSoLuong()) {
                response.sendRedirect(request.getContextPath() + "/dich-vu?error=data");
                return;
            }

            SuDungDichVu item = new SuDungDichVu();
            item.setMaDatPhong(maDatPhong);
            item.setMaDV(maDV);
            item.setSoLuong(soLuong);
            item.setThanhTien(dv.getGia() * soLuong);
            item.setNgaySuDung(new Timestamp(System.currentTimeMillis()));

            if (suDungDichVuDAO.insertSuDungDichVu(item)) {
                response.sendRedirect(request.getContextPath() + "/dich-vu?success=true");
            } else {
                response.sendRedirect(request.getContextPath() + "/dich-vu?error=save");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/dich-vu?error=data");
        }
    }
}
