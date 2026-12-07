package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.dao.HoaDonDAO;
import com.nhom4.hotel.dao.SuDungDichVuDAO;
import com.nhom4.hotel.email.EmailService;
import com.nhom4.hotel.email.EmailTemplate;
import com.nhom4.hotel.entity.DatPhong;
import com.nhom4.hotel.entity.HoaDon;
import com.nhom4.hotel.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/invoices")
public class PaymentServlet extends HttpServlet {

    private final HoaDonDAO hoaDonDAO =
            new HoaDonDAO();

    private final DatPhongDAO datPhongDAO =
            new DatPhongDAO();

    private final SuDungDichVuDAO suDungDichVuDAO =
            new SuDungDichVuDAO();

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

        String status =
                ParamUtil.getString(
                        req,
                        "status"
                );

        req.setAttribute(
                "invoices",
                hoaDonDAO.search(
                        keyword,
                        status
                )
        );

        req.getRequestDispatcher(
                "/views/frontdesk/invoices.jsp"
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

        String phuongThuc =
                ParamUtil.getString(
                        req,
                        "phuongThuc"
                );

        HoaDon hoaDon =
                id == null
                        ? null
                        : hoaDonDAO.findById(id);

        if (hoaDon == null
                || "Đã thanh toán".equals(
                        hoaDon.getTrangThai()
                )) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/invoices?error=1"
            );

            return;
        }

        String paymentMethod =
                phuongThuc == null
                        || phuongThuc.isBlank()
                        ? "Tiền mặt"
                        : phuongThuc;

        hoaDonDAO.markPaid(
                hoaDon.getId(),
                paymentMethod
        );

        // Chỉ cập nhật hóa đơn. Đơn vẫn ở trạng thái "Đã nhận phòng"
        // cho tới khi lễ tân thực hiện trả phòng.

        DatPhong booking =
                datPhongDAO.findById(
                        hoaDon.getDatPhongId()
                );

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

                        "Thanh toán thành công | Pleiades Hotel",

                        EmailTemplate.paymentSuccess(
                                booking,
                                paymentMethod,
                                hoaDon.getTongTien(),
                                suDungDichVuDAO.getListSuDungDichVuByDatPhongId(booking.getId())
                        ),

                        logoPath
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        resp.sendRedirect(
                req.getContextPath()
                        + "/invoices?success=1"
        );
    }
}