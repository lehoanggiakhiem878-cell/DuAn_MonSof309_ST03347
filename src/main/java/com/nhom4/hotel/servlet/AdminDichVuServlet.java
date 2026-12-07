package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DichVuDAO;
import com.nhom4.hotel.entity.DichVu;
import com.nhom4.hotel.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class AdminDichVuServlet extends HttpServlet {
    private final DichVuDAO dao = new DichVuDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getServletPath();
        
        switch (action) {
            case "/admin/services/delete":
                int maDVDel = ParamUtil.getInt(request, "id");
                dao.deleteDichVu(maDVDel);
                response.sendRedirect(request.getContextPath() + "/admin/services");
                break;
            case "/admin/services/edit":
                int idSua = ParamUtil.getInt(request, "id");
                DichVu dv = dao.getDichVuById(idSua);
                request.setAttribute("dv", dv);
                
                List<DichVu> listEdit = dao.getAllDichVu();
                request.setAttribute("listDV", listEdit);
                
                request.getRequestDispatcher("/views/services/admin-list.jsp").forward(request, response);
                break;
            default:
                List<DichVu> list = dao.getAllDichVu();
                String keyword = request.getParameter("keyword");
                if (keyword != null && !keyword.isBlank()) {
                    String kw = keyword.trim().toLowerCase();
                    list = list.stream()
                            .filter(item -> item.getTenDV() != null && item.getTenDV().toLowerCase().contains(kw))
                            .toList();
                }
                request.setAttribute("listDV", list);
                request.getRequestDispatcher("/views/services/admin-list.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        Integer maDV = ParamUtil.getInt(request, "maDV");
        String tenDV = request.getParameter("tenDV");
        String giaStr = request.getParameter("gia");
        double gia = (giaStr != null && !giaStr.isEmpty()) ? Double.parseDouble(giaStr) : 0;
        String moTa = request.getParameter("moTa");
        String hinhAnh = request.getParameter("hinhAnh");
        Integer gioiHan = ParamUtil.getInt(request, "gioiHanSoLuong");
        if (gioiHan == null || gioiHan < 1) gioiHan = 1;

        DichVu dv = new DichVu();
        dv.setTenDV(tenDV);
        dv.setGia(gia);
        dv.setMoTa(moTa);
        dv.setHinhAnh(hinhAnh);
        dv.setGioiHanSoLuong(gioiHan);

        if (maDV == null || maDV == 0) {
            dao.insertDichVu(dv);
        } else {
            dv.setMaDV(maDV);
            dao.updateDichVu(dv);
        }
        
        response.sendRedirect(request.getContextPath() + "/admin/services");
    }
}