package com.nhom4.hotel.servlet;

import java.io.IOException;
import java.util.List;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.email.EmailService;
import com.nhom4.hotel.email.EmailTemplate;
import com.nhom4.hotel.entity.DatPhong;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/booking-confirm")
public class BookingConfirmServlet extends HttpServlet {

    private DatPhongDAO dao =
            new DatPhongDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        List<DatPhong> list =
                dao.findChoXacNhan();

        request.setAttribute(
                "list",
                list
        );

        request.getRequestDispatcher(
                "/views/bookings/booking-confirm.jsp"
        ).forward(
                request,
                response
        );
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        int id =
                Integer.parseInt(
                        request.getParameter(
                                "id"
                        )
                );

        dao.updateStatus(
                id,
                "Đã xác nhận"
        );

        DatPhong booking =
                dao.findById(id);

        if (booking != null
                && booking.getEmailKhach() != null
                && !booking.getEmailKhach().isBlank()) {

            try {

                String logoPath =
                        getServletContext()
                                .getRealPath(
                                        "/images/logo.png"
                                );

                EmailService.sendWithLogo(
                        booking.getEmailKhach(),

                        "Đặt phòng #"
                                + booking.getId()
                                + " đã được xác nhận | Pleiades Hotel",

                        EmailTemplate.bookingConfirmed(
                                booking
                        ),

                        logoPath
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        response.sendRedirect(
                request.getContextPath()
                        + "/booking-confirm"
        );
    }
}