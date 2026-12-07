package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DichVuDAO;
import com.nhom4.hotel.dao.SuDungDichVuDAO;
import com.nhom4.hotel.entity.DichVu;
import com.nhom4.hotel.entity.SuDungDichVu;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

@WebServlet(name = "SuDungDichVuServlet", urlPatterns = {"/admin/su-dung-dich-vu"})
public class SuDungDichVuServlet extends HttpServlet {
    private final SuDungDichVuDAO sddvDao = new SuDungDichVuDAO();
    private final DichVuDAO dvDao = new DichVuDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/admin/services");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
        	int maDatPhong = Integer.parseInt(request.getParameter("datPhongId"));
        	int maDV = Integer.parseInt(request.getParameter("dichVuId"));
            int soLuong = Integer.parseInt(request.getParameter("soLuong"));

            // Lấy giá dịch vụ để tính thành tiền tự động
            DichVu dv = dvDao.getDichVuById(maDV);
            if (dv == null || soLuong < 1 || soLuong > dv.getGioiHanSoLuong()) {
                response.sendRedirect(request.getContextPath() + "/admin/services?error=limit");
                return;
            }
            double thanhTien = (dv != null) ? (dv.getGia() * soLuong) : 0;

            SuDungDichVu sddv = new SuDungDichVu();
            sddv.setMaDatPhong(maDatPhong);
            sddv.setMaDV(maDV);
            sddv.setSoLuong(soLuong);
            sddv.setThanhTien(thanhTien);
            sddv.setNgaySuDung(new Timestamp(System.currentTimeMillis()));

            sddvDao.insertSuDungDichVu(sddv);
            response.sendRedirect(request.getContextPath() + "/admin/su-dung-dich-vu?success=true");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/su-dung-dich-vu?error=true");
        }
    }
}