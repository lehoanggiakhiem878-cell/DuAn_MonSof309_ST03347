package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.dao.DichVuDAO;
import com.nhom4.hotel.dao.HoaDonDAO;
import com.nhom4.hotel.dao.PhongDAO;
import com.nhom4.hotel.dao.SuDungDichVuDAO;
import com.nhom4.hotel.email.EmailService;
import com.nhom4.hotel.email.EmailTemplate;
import com.nhom4.hotel.entity.DatPhong;
import com.nhom4.hotel.entity.HoaDon;
import com.nhom4.hotel.entity.NguoiDung;
import com.nhom4.hotel.entity.SuDungDichVu;
import com.nhom4.hotel.util.AuthUtil;
import com.nhom4.hotel.util.DateUtil;
import com.nhom4.hotel.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/checkout")
public class CheckOutServlet extends HttpServlet {

    private final DatPhongDAO datPhongDAO =
            new DatPhongDAO();

    private final PhongDAO phongDAO =
            new PhongDAO();

    private final HoaDonDAO hoaDonDAO =
            new HoaDonDAO();

    private final DichVuDAO dichVuDAO =
            new DichVuDAO();

    private final SuDungDichVuDAO suDungDichVuDAO =
            new SuDungDichVuDAO();

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        Integer id =
                ParamUtil.getInt(
                        req,
                        "id"
                );

        if (id != null) {

            DatPhong booking =
                    datPhongDAO.findById(id);

            if (booking != null) {

                double tienDV =
                        dichVuDAO
                                .getTongTienDichVuByDatPhongId(
                                        booking.getId()
                                );

                booking.setTongTienDichVu(
                        BigDecimal.valueOf(
                                tienDV
                        )
                );

                List<SuDungDichVu> listSuDungDV =
                        dichVuDAO
                                .getListSuDungDichVuByDatPhongId(
                                        booking.getId()
                                );

                req.setAttribute(
                        "booking",
                        booking
                );

                req.setAttribute(
                        "listSuDungDV",
                        listSuDungDV
                );

                req.getRequestDispatcher(
                        "/views/frontdesk/checkout-detail.jsp"
                ).forward(req, resp);

                return;
            }
        }

        String keyword =
                ParamUtil.getString(
                        req,
                        "keyword"
                );

        List<DatPhong> bookings =
                datPhongDAO
                        .findReadyForCheckout(
                                keyword
                        );

        if (bookings != null) {

            for (DatPhong b : bookings) {

                double tienDV =
                        dichVuDAO
                                .getTongTienDichVuByDatPhongId(
                                        b.getId()
                                );

                b.setTongTienDichVu(
                        BigDecimal.valueOf(
                                tienDV
                        )
                );
            }
        }

        req.setAttribute(
                "bookings",
                bookings
        );

        req.getRequestDispatcher(
                "/views/frontdesk/checkout.jsp"
        ).forward(req, resp);
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        NguoiDung user =
                AuthUtil.getUser(
                        req.getSession(false)
                );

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
                || !"Đã nhận phòng".equals(
                        booking.getTrangThai()
                )) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/checkout?error=1"
            );

            return;
        }

        HoaDon existingInvoice =
                hoaDonDAO.findByDatPhongId(
                        booking.getId()
                );

        if (existingInvoice != null) {

            if ("Đã thanh toán".equals(
                    existingInvoice.getTrangThai()
            )) {

                datPhongDAO.updateStatus(
                        booking.getId(),
                        "Đã trả phòng"
                );

                phongDAO.updateStatus(
                        booking.getPhongId(),
                        "Trống"
                );

                sendCheckoutSuccessEmail(
                        booking,
                        existingInvoice.getTongTien()
                );

                resp.sendRedirect(
                        req.getContextPath()
                                + "/invoices?success=1"
                );

            } else {
                // Chưa thanh toán: không xác nhận trả phòng và không gửi mail thanh toán thành công.
                // Chỉ gửi email yêu cầu khách hoàn tất thanh toán trước khi trả phòng.
                long soDem = DateUtil.nights(booking.getNgayNhan().toLocalDate(), booking.getNgayTra().toLocalDate());
                BigDecimal tienPhong = booking.getGiaPhong().multiply(BigDecimal.valueOf(soDem));
                BigDecimal tongTienDichVu = BigDecimal.valueOf(
                        dichVuDAO.getTongTienDichVuByDatPhongId(booking.getId()));
                sendPaymentRequiredEmail(booking, tienPhong, tongTienDichVu, existingInvoice.getTongTien());

                resp.sendRedirect(
                        req.getContextPath()
                                + "/invoices?paymentRequired=1"
                );
            }

            return;
        }

        long soDem =
                DateUtil.nights(
                        booking
                                .getNgayNhan()
                                .toLocalDate(),

                        booking
                                .getNgayTra()
                                .toLocalDate()
                );

        BigDecimal tienPhong =
                booking.getGiaPhong()
                        .multiply(
                                BigDecimal.valueOf(
                                        soDem
                                )
                        );

        double tienDV =
                dichVuDAO
                        .getTongTienDichVuByDatPhongId(
                                booking.getId()
                        );

        BigDecimal tongTienDichVu =
                BigDecimal.valueOf(
                        tienDV
                );

        BigDecimal tongTien = tienPhong.add(tongTienDichVu).subtract(booking.getTienCoc());
        if (tongTien.signum() < 0) tongTien = BigDecimal.ZERO;

        HoaDon hoaDon =
                new HoaDon();

        hoaDon.setDatPhongId(
                booking.getId()
        );

        hoaDon.setNhanVienId(
                user.getId()
        );

        hoaDon.setTongTien(
                tongTien
        );

        hoaDon.setTrangThai(
                "Chưa thanh toán"
        );

        hoaDonDAO.insert(
                hoaDon
        );

        // Chưa trả phòng/chưa giải phóng phòng. Hóa đơn phải được thanh toán trước.
        // Gửi mail yêu cầu thanh toán, tuyệt đối không gửi mail xác nhận trả phòng/thanh toán.
        sendPaymentRequiredEmail(booking, tienPhong, tongTienDichVu, tongTien);

        resp.sendRedirect(
                req.getContextPath()
                        + "/invoices?paymentRequired=1"
        );
    }

    private void sendPaymentRequiredEmail(
            DatPhong booking,
            BigDecimal tienPhong,
            BigDecimal tienDichVu,
            BigDecimal tongTien
    ) {
        if (booking.getEmailKhach() == null || booking.getEmailKhach().isBlank()) {
            return;
        }

        try {
            String logoPath = getServletContext().getRealPath("/images/logo.png");
            EmailService.sendWithLogo(
                    booking.getEmailKhach(),
                    "Yêu cầu thanh toán trước khi trả phòng | Pleiades Hotel",
                    EmailTemplate.paymentRequiredBeforeCheckOut(
                            booking,
                            tienPhong,
                            tienDichVu,
                            booking.getTienCoc(),
                            tongTien,
                            suDungDichVuDAO.getByDatPhong(booking.getId())
                    ),
                    logoPath
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendCheckoutSuccessEmail(
            DatPhong booking,
            BigDecimal tongTien
    ) {
        if (booking.getEmailKhach() == null || booking.getEmailKhach().isBlank()) {
            return;
        }

        try {
            long soDem = DateUtil.nights(
                    booking.getNgayNhan().toLocalDate(),
                    booking.getNgayTra().toLocalDate()
            );

            BigDecimal tienPhong = booking.getGiaPhong()
                    .multiply(BigDecimal.valueOf(soDem));

            BigDecimal tienDichVu = BigDecimal.valueOf(
                    dichVuDAO.getTongTienDichVuByDatPhongId(booking.getId())
            );

            String logoPath = getServletContext().getRealPath("/images/logo.png");

            EmailService.sendWithLogo(
                    booking.getEmailKhach(),
                    "Xác nhận trả phòng #" + booking.getId() + " | Pleiades Hotel",
                    EmailTemplate.checkOut(
                            booking,
                            tienPhong,
                            tienDichVu,
                            booking.getTienCoc(),
                            tongTien,
                            suDungDichVuDAO.getByDatPhong(booking.getId())
                    ),
                    logoPath
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}