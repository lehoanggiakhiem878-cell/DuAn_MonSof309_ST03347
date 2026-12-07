package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.dao.DichVuDAO;
import com.nhom4.hotel.dao.HoaDonDAO;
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

@WebServlet("/booking/payment")
public class BookingPaymentServlet extends HttpServlet {

    private final DatPhongDAO datPhongDAO =
            new DatPhongDAO();

    private final HoaDonDAO hoaDonDAO =
            new HoaDonDAO();

    private final DichVuDAO dichVuDAO =
            new DichVuDAO();

    private final com.nhom4.hotel.dao.SuDungDichVuDAO suDungDichVuDAO =
            new com.nhom4.hotel.dao.SuDungDichVuDAO();

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        NguoiDung user =
                AuthUtil.getUser(
                        req.getSession(false)
                );

        if (user == null) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/login"
            );

            return;
        }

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
                || booking.getKhachHangId() != user.getId()) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/bookings"
            );

            return;
        }

        HoaDon invoice =
                hoaDonDAO.findByDatPhongId(
                        booking.getId()
                );

        String mode =
                resolveMode(
                        booking,
                        invoice
                );

        if (mode == null) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/bookings?paid=already"
            );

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

        BigDecimal tienDichVu =
                BigDecimal.valueOf(
                        dichVuDAO
                                .getTongTienDichVuByDatPhongId(
                                        booking.getId()
                                )
                );

        BigDecimal tongTien;

        if ("postpay".equals(mode)) {
            tongTien = invoice.getTongTien();
        } else if ("deposit".equals(mode)) {
            // Đặt xa từ 30 ngày: cọc 30% tiền phòng, tối thiểu 200.000đ.
            BigDecimal fullRoom = tienPhong;
            tongTien = fullRoom.multiply(new BigDecimal("0.30"));
            BigDecimal minimum = new BigDecimal("200000");
            if (tongTien.compareTo(minimum) < 0) tongTien = minimum.min(fullRoom);
        } else {
            tongTien = tienPhong.add(tienDichVu).subtract(booking.getTienCoc());
            if (tongTien.signum() < 0) tongTien = BigDecimal.ZERO;
        }

        List<SuDungDichVu> dichVuDaDung =
                suDungDichVuDAO.getListSuDungDichVuByDatPhongId(booking.getId());

        req.setAttribute(
                "dichVuDaDung",
                dichVuDaDung
        );

        req.setAttribute(
                "booking",
                booking
        );

        req.setAttribute(
                "soDem",
                soDem
        );

        req.setAttribute(
                "tienPhong",
                tienPhong
        );

        req.setAttribute(
                "tienDichVu",
                tienDichVu
        );

        req.setAttribute(
                "tongTien",
                tongTien
        );

        req.setAttribute(
                "mode",
                mode
        );

        req.getRequestDispatcher(
                "/views/bookings/payment.jsp"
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

        if (user == null) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/login"
            );

            return;
        }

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

        DatPhong booking =
                id == null
                        ? null
                        : datPhongDAO.findById(id);

        if (booking == null
                || booking.getKhachHangId() != user.getId()) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/bookings"
            );

            return;
        }

        HoaDon invoice =
                hoaDonDAO.findByDatPhongId(
                        booking.getId()
                );

        String mode =
                resolveMode(
                        booking,
                        invoice
                );

        if (mode == null) {

            resp.sendRedirect(
                    req.getContextPath()
                            + "/bookings?paid=already"
            );

            return;
        }

        if (phuongThuc == null
                || phuongThuc.isBlank()) {

            phuongThuc =
                    "Tiền mặt";
        }

        BigDecimal tongTien;

        if ("deposit".equals(mode)) {
            long soDem = DateUtil.nights(booking.getNgayNhan().toLocalDate(), booking.getNgayTra().toLocalDate());
            BigDecimal tienPhong = booking.getGiaPhong().multiply(BigDecimal.valueOf(soDem));
            tongTien = tienPhong.multiply(new BigDecimal("0.30"));
            BigDecimal minimum = new BigDecimal("200000");
            if (tongTien.compareTo(minimum) < 0) tongTien = minimum.min(tienPhong);
            datPhongDAO.markDepositPaid(booking.getId(), tongTien);
        } else if ("postpay".equals(mode)) {

            hoaDonDAO.markPaid(
                    invoice.getId(),
                    phuongThuc
            );

            // Thanh toán trước không đồng nghĩa với đã trả phòng.
            // Giữ nguyên trạng thái để khách vẫn có thể check-in.
            tongTien =
                    invoice.getTongTien();

        } else {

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

            BigDecimal tienDichVu =
                    BigDecimal.valueOf(
                            dichVuDAO
                                    .getTongTienDichVuByDatPhongId(
                                            booking.getId()
                                    )
                    );

            tongTien = tienPhong.add(tienDichVu).subtract(booking.getTienCoc());
            if (tongTien.signum() < 0) tongTien = BigDecimal.ZERO;

            HoaDon hoaDon =
                    new HoaDon();

            hoaDon.setDatPhongId(
                    booking.getId()
            );

            hoaDon.setNhanVienId(
                    null
            );

            hoaDon.setTongTien(
                    tongTien
            );

            hoaDon.setPhuongThuc(
                    phuongThuc
            );

            hoaDon.setTrangThai(
                    "Đã thanh toán"
            );

            hoaDonDAO.insert(
                    hoaDon
            );
        }

        if ("deposit".equals(mode)) {
            sendDepositPaidEmail(booking, phuongThuc, tongTien);
        } else {
            sendPaidEmail(booking, phuongThuc, tongTien);
        }

        resp.sendRedirect(
                req.getContextPath()
                        + "/bookings?paid=1"
        );
    }

    private String resolveMode(
            DatPhong booking,
            HoaDon invoice
    ) {

        if ("Chờ đặt cọc".equals(booking.getTrangThai()) && !booking.isDaDatCoc()) {
            return "deposit";
        }

        if (invoice != null) {

            if ("Đã thanh toán".equals(
                    invoice.getTrangThai()
            )) {

                return null;
            }

            return "postpay";
        }

        if ("Đã xác nhận".equals(
                booking.getTrangThai()
        )
                ||
                "Đã nhận phòng".equals(
                        booking.getTrangThai()
                )) {

            return "prepay";
        }

        return null;
    }


    private void sendDepositPaidEmail(
            DatPhong booking,
            String phuongThuc,
            BigDecimal tienCoc
    ) {
        if (booking.getEmailKhach() == null || booking.getEmailKhach().isBlank()) return;
        try {
            String logoPath = getServletContext().getRealPath("/images/logo.png");
            EmailService.sendWithLogo(
                    booking.getEmailKhach(),
                    "Thanh toán tiền cọc thành công | Pleiades Hotel",
                    EmailTemplate.depositSuccess(booking, phuongThuc, tienCoc),
                    logoPath
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendPaidEmail(
            DatPhong booking,
            String phuongThuc,
            BigDecimal tongTien
    ) {

        if (booking.getEmailKhach() == null
                || booking.getEmailKhach().isBlank()) {

            return;
        }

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
                            phuongThuc,
                            tongTien,
                            suDungDichVuDAO.getListSuDungDichVuByDatPhongId(booking.getId())
                    ),

                    logoPath
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}