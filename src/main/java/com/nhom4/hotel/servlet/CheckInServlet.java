package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.dao.PhongDAO;
import com.nhom4.hotel.email.EmailService;
import com.nhom4.hotel.email.EmailTemplate;
import com.nhom4.hotel.entity.DatPhong;
import com.nhom4.hotel.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/checkin")
public class CheckInServlet extends HttpServlet {

    private final DatPhongDAO datPhongDAO =
            new DatPhongDAO();

    private final PhongDAO phongDAO =
            new PhongDAO();

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        String keyword =
                ParamUtil.getString(
                        req,
                        "keyword"
                );

        req.setAttribute(
                "bookings",
                datPhongDAO.search(
                        keyword,
                        "Đã xác nhận"
                )
        );

        req.getRequestDispatcher(
                "/views/frontdesk/checkin.jsp"
        ).forward(req, resp);
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        Integer id =
                ParamUtil.getInt(
                        req,
                        "id"
                );

        DatPhong booking =
                id == null
                        ? null
                        : datPhongDAO.findById(id);

        if (booking == null
                || !"Đã xác nhận".equals(
                        booking.getTrangThai()
                )) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/checkin?error=1"
            );

            return;
        }

        datPhongDAO.updateStatus(
                booking.getId(),
                "Đã nhận phòng"
        );

        booking =
                datPhongDAO.findById(id);

        try {

            if (booking.getEmailKhach() != null
                    && !booking.getEmailKhach().isBlank()) {

                String logoPath =
                        getServletContext()
                                .getRealPath(
                                        "/images/logo.png"
                                );

                EmailService.sendWithLogo(
                        booking.getEmailKhach(),

                        "Xác nhận nhận phòng | Pleiades Hotel",

                        EmailTemplate.checkIn(
                                booking
                        ),

                        logoPath
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        phongDAO.updateStatus(
                booking.getPhongId(),
                "Đang sử dụng"
        );

        resp.sendRedirect(
                req.getContextPath()
                        + "/checkin?success=1"
        );
    }
}