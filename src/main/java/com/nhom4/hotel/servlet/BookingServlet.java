package com.nhom4.hotel.servlet;

import com.nhom4.hotel.dao.DatPhongDAO;
import com.nhom4.hotel.dao.PhongDAO;
import com.nhom4.hotel.email.EmailService;
import com.nhom4.hotel.email.EmailTemplate;
import com.nhom4.hotel.entity.DatPhong;
import com.nhom4.hotel.entity.NguoiDung;
import com.nhom4.hotel.entity.Phong;
import com.nhom4.hotel.util.AuthUtil;
import com.nhom4.hotel.util.DateUtil;
import com.nhom4.hotel.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet(urlPatterns = {"/booking/create", "/bookings", "/booking/status"})
public class BookingServlet extends HttpServlet {

    private final DatPhongDAO datPhongDAO = new DatPhongDAO();
    private final PhongDAO phongDAO = new PhongDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();

        NguoiDung user =
                AuthUtil.getUser(req.getSession(false));

        if ("/booking/create".equals(path)) {

            Integer roomId =
                    ParamUtil.getInt(req, "roomId");

            Phong room =
                    roomId == null
                            ? null
                            : phongDAO.findById(roomId);

            if (room == null) {

                resp.sendRedirect(
                        req.getContextPath() + "/rooms"
                );

                return;
            }

            req.setAttribute(
                    "room",
                    room
            );

            req.setAttribute(
                    "ngayNhan",
                    ParamUtil.getString(
                            req,
                            "ngayNhan"
                    )
            );

            req.setAttribute(
                    "ngayTra",
                    ParamUtil.getString(
                            req,
                            "ngayTra"
                    )
            );

            req.getRequestDispatcher(
                    "/views/bookings/create.jsp"
            ).forward(req, resp);

            return;
        }

        req.setAttribute(
                "bookings",
                datPhongDAO.findByKhachHang(
                        user.getId()
                )
        );

        req.getRequestDispatcher(
                "/views/bookings/list.jsp"
        ).forward(req, resp);
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException, ServletException {

        String path =
                req.getServletPath();

        NguoiDung user =
                AuthUtil.getUser(
                        req.getSession(false)
                );

        if ("/booking/create".equals(path)) {

            createBooking(
                    req,
                    resp,
                    user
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

        // Khách được hủy khi đơn chưa phát sinh bất kỳ khoản thanh toán nào.
        // Bao gồm: Chờ đặt cọc, Chờ xác nhận và Đã xác nhận.
        boolean chuaThanhToan = booking != null
                && !booking.isDaDatCoc()
                && (booking.getHoaDonTrangThai() == null
                    || !"Đã thanh toán".equals(booking.getHoaDonTrangThai()));

        boolean trangThaiChoPhepHuy = booking != null
                && ("Chờ đặt cọc".equals(booking.getTrangThai())
                    || "Chờ xác nhận".equals(booking.getTrangThai())
                    || "Đã xác nhận".equals(booking.getTrangThai()));

        if (booking != null
                && booking.getKhachHangId() == user.getId()
                && chuaThanhToan
                && trangThaiChoPhepHuy) {

            datPhongDAO.updateStatus(
                    booking.getId(),
                    "Đã hủy"
            );

            DatPhong cancelledBooking =
                    datPhongDAO.findById(
                            booking.getId()
                    );

            if (cancelledBooking != null
                    && cancelledBooking.getEmailKhach() != null
                    && !cancelledBooking.getEmailKhach().isBlank()) {

                try {

                    String logoPath =
                            getServletContext()
                                    .getRealPath(
                                            "/images/logo.png"
                                    );

                    EmailService.sendWithLogo(
                            cancelledBooking.getEmailKhach(),

                            "Đã hủy đặt phòng #"
                                    + cancelledBooking.getId()
                                    + " | Pleiades Hotel",

                            EmailTemplate.bookingCancelled(
                                    cancelledBooking
                            ),

                            logoPath
                    );

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        resp.sendRedirect(
                req.getContextPath()
                        + "/bookings"
        );
    }

    private void createBooking(
            HttpServletRequest req,
            HttpServletResponse resp,
            NguoiDung user
    ) throws IOException, ServletException {

        Integer roomId =
                ParamUtil.getInt(
                        req,
                        "roomId"
                );

        LocalDate ngayNhan =
                ParamUtil.getDate(
                        req,
                        "ngayNhan"
                );

        LocalDate ngayTra =
                ParamUtil.getDate(
                        req,
                        "ngayTra"
                );

        Integer soNguoiLonParam = ParamUtil.getInt(req, "soNguoiLon");
        Integer soTreEmParam = ParamUtil.getInt(req, "soTreEm");
        int soNguoiLon = soNguoiLonParam == null || soNguoiLonParam < 1 ? 1 : soNguoiLonParam;
        int soTreEm = soTreEmParam == null || soTreEmParam < 0 ? 0 : soTreEmParam;
        String yeuCauDacBiet = req.getParameter("yeuCauDacBiet");
        if (yeuCauDacBiet != null) yeuCauDacBiet = yeuCauDacBiet.trim();

        Phong room =
                roomId == null
                        ? null
                        : phongDAO.findById(roomId);

        String error = null;

        if (room == null) {

            error =
                    "Phòng không tồn tại.";

        } else if (
                ngayNhan == null
                        || ngayTra == null
        ) {

            error =
                    "Vui lòng chọn đầy đủ ngày nhận và ngày trả phòng.";

        } else if (
                !ngayTra.isAfter(ngayNhan)
        ) {

            error =
                    "Ngày trả phòng phải sau ngày nhận phòng.";

        } else if (
                ngayNhan.isBefore(
                        LocalDate.now()
                )
        ) {

            error =
                    "Ngày nhận phòng không được ở quá khứ.";

        } else if (
                soNguoiLon + soTreEm > room.getSucChua()
        ) {
            error = "Tổng số khách vượt quá sức chứa của phòng (" + room.getSucChua() + " khách).";
        } else if (
                datPhongDAO.hasOverlap(
                        roomId,
                        ngayNhan,
                        ngayTra,
                        null
                )
        ) {

            error =
                    "Phòng đã có người đặt trong khoảng thời gian này, vui lòng chọn ngày khác.";
        }

        if (error != null) {

            req.setAttribute(
                    "error",
                    error
            );

            req.setAttribute(
                    "room",
                    room
            );

            req.setAttribute(
                    "ngayNhan",
                    req.getParameter(
                            "ngayNhan"
                    )
            );

            req.setAttribute(
                    "ngayTra",
                    req.getParameter(
                            "ngayTra"
                    )
            );
            req.setAttribute("soNguoiLon", req.getParameter("soNguoiLon"));
            req.setAttribute("soTreEm", req.getParameter("soTreEm"));
            req.setAttribute("yeuCauDacBiet", req.getParameter("yeuCauDacBiet"));

            req.getRequestDispatcher(
                    "/views/bookings/create.jsp"
            ).forward(req, resp);

            return;
        }

        DatPhong booking =
                new DatPhong();

        booking.setKhachHangId(
                user.getId()
        );

        booking.setPhongId(
                roomId
        );

        booking.setNgayNhan(
                DateUtil.sqlDate(
                        ngayNhan
                )
        );

        booking.setNgayTra(
                DateUtil.sqlDate(
                        ngayTra
                )
        );

        booking.setSoNguoiLon(soNguoiLon);
        booking.setSoTreEm(soTreEm);
        booking.setYeuCauDacBiet(yeuCauDacBiet);

        boolean canDatCoc = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), ngayNhan) >= 30;

        booking.setTrangThai(
                canDatCoc ? "Chờ đặt cọc" : "Chờ xác nhận"
        );

        datPhongDAO.insert(
                booking
        );

        try {

            if (user.getEmail() != null
                    && !user.getEmail().isBlank()) {

                String logoPath =
                        getServletContext()
                                .getRealPath(
                                        "/images/logo.png"
                                );

                String html =
                        EmailTemplate.bookingCreated(
                                user.getHoTen(),
                                room.getSoPhong(),
                                DateUtil.sqlDate(ngayNhan),
                                DateUtil.sqlDate(ngayTra),
                                booking.getTrangThai(),
                                soNguoiLon,
                                soTreEm,
                                yeuCauDacBiet
                        );

                EmailService.sendWithLogo(
                        user.getEmail(),
                        "Xác nhận đặt phòng | Pleiades Hotel",
                        html,
                        logoPath
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        resp.sendRedirect(
                req.getContextPath()
                        + "/bookings"
        );
    }
}