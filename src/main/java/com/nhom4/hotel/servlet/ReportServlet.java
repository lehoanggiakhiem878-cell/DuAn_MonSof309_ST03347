package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.dao.HoaDonDAO;
import com.nhom4.hotel.util.ParamUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

@WebServlet("/admin/reports")
public class ReportServlet extends HttpServlet {
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final DatPhongDAO datPhongDAO = new DatPhongDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate tuNgay = ParamUtil.getDate(req, "tuNgay");
        LocalDate denNgay = ParamUtil.getDate(req, "denNgay");
        LocalDate today = LocalDate.now();
        if (tuNgay == null) tuNgay = LocalDate.of(today.getYear(), 1, 1);
        if (denNgay == null) denNgay = today;
        if (tuNgay.isAfter(denNgay)) {
            LocalDate tmp = tuNgay; tuNgay = denNgay; denNgay = tmp;
        }

        double tongDoanhThu = hoaDonDAO.getTongDoanhThu(tuNgay, denNgay);
        int tongHoaDon = hoaDonDAO.getTongHoaDon(tuNgay, denNgay);
        Map<String, Double> bieuDoDoanhThu = hoaDonDAO.getDoanhThuTheoKhoang(tuNgay, denNgay);
        Map<String, Integer> thongKeTrangThai = datPhongDAO.thongKeTheoTrangThai(tuNgay, denNgay);

        req.setAttribute("tuNgay", tuNgay);
        req.setAttribute("denNgay", denNgay);
        req.setAttribute("tongDoanhThu", tongDoanhThu);
        req.setAttribute("tongHoaDon", tongHoaDon);
        req.setAttribute("bieuDoDoanhThu", bieuDoDoanhThu);
        req.setAttribute("thongKeTrangThai", thongKeTrangThai);
        req.setAttribute("tongDatPhong", thongKeTrangThai.values().stream().mapToInt(Integer::intValue).sum());
        req.getRequestDispatcher("/views/report.jsp").forward(req, resp);
    }
}
