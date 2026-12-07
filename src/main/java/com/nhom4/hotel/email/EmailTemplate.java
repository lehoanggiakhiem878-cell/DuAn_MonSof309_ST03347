package com.nhom4.hotel.email;

import com.nhom4.hotel.entity.DatPhong;
import com.nhom4.hotel.entity.SuDungDichVu;
import java.util.List;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EmailTemplate {

    private static final String HOTEL_NAME =
            "Pleiades Hotel";

    private static final String HOTEL_EMAIL =
            "phuhmts02625@gmail.com";

    private static String money(
            BigDecimal value
    ) {

        if (value == null) {
            return "0 đ";
        }

        NumberFormat format =
                NumberFormat.getNumberInstance(
                        new Locale("vi", "VN")
                );

        return format.format(value) + " đ";
    }

    private static String date(
            Date value
    ) {

        if (value == null) {
            return "";
        }

        return new SimpleDateFormat(
                "dd/MM/yyyy"
        ).format(value);
    }

    private static String row(
            String label,
            String value
    ) {

        return """
                <tr>
                    <td style="
                        padding:13px 0;
                        color:#64748b;
                        font-size:14px;
                        border-bottom:1px solid #e5e7eb;
                    ">
                        %s
                    </td>

                    <td style="
                        padding:13px 0;
                        color:#0f172f;
                        font-size:14px;
                        font-weight:700;
                        text-align:right;
                        border-bottom:1px solid #e5e7eb;
                    ">
                        %s
                    </td>
                </tr>
                """.formatted(
                label,
                value
        );
    }

    private static String infoBox(
            String rows
    ) {

        return """
                <table
                    width="100%%"
                    cellpadding="0"
                    cellspacing="0"
                    border="0"
                    style="
                        margin-top:22px;
                        background:#f8fafc;
                        border:1px solid #e5e7eb;
                        border-radius:12px;
                    "
                >
                    <tr>
                        <td style="padding:5px 20px;">

                            <table
                                width="100%%"
                                cellpadding="0"
                                cellspacing="0"
                                border="0"
                            >
                                %s
                            </table>

                        </td>
                    </tr>
                </table>
                """.formatted(rows);
    }

    private static String layout(
            String badge,
            String title,
            String description,
            String content
    ) {

        return """
                <!DOCTYPE html>

                <html>

                <head>
                    <meta charset="UTF-8">
                    <meta
                        name="viewport"
                        content="width=device-width, initial-scale=1.0"
                    >
                </head>

                <body style="
                    margin:0;
                    padding:0;
                    background:#f6f8fb;
                    font-family:Arial,'Segoe UI',sans-serif;
                    color:#0f172a;
                ">

                <table
                    width="100%%"
                    cellpadding="0"
                    cellspacing="0"
                    border="0"
                    style="
                        width:100%%;
                        background:#f6f8fb;
                        padding:35px 12px;
                    "
                >

                    <tr>

                        <td align="center">

                            <table
                                width="620"
                                cellpadding="0"
                                cellspacing="0"
                                border="0"
                                style="
                                    width:100%%;
                                    max-width:620px;
                                    background:#ffffff;
                                    border-radius:18px;
                                    overflow:hidden;
                                    border:1px solid #e5eaf2;
                                    box-shadow:0 10px 30px rgba(15,23,47,.08);
                                "
                            >

                                <tr>

                                    <td style="
                                        background:#0f172f;
                                        padding:28px 32px;
                                    ">

                                        <table
                                            width="100%%"
                                            cellpadding="0"
                                            cellspacing="0"
                                            border="0"
                                        >

                                            <tr>

                                                <td
                                                    width="72"
                                                    valign="middle"
                                                >

                                                    <table
                                                        cellpadding="0"
                                                        cellspacing="0"
                                                        border="0"
                                                        style="
                                                            background:#ffffff;
                                                            border-radius:50%%;
                                                        "
                                                    >

                                                        <tr>

                                                            <td style="
                                                                padding:5px;
                                                            ">

                                                                <img
                                                                    src="cid:hotelLogo"
                                                                    width="58"
                                                                    height="58"
                                                                    alt="Pleiades Hotel"
                                                                    style="
                                                                        display:block;
                                                                        width:58px;
                                                                        height:58px;
                                                                        border-radius:50%%;
                                                                    "
                                                                >

                                                            </td>

                                                        </tr>

                                                    </table>

                                                </td>

                                                <td
                                                    valign="middle"
                                                    style="
                                                        padding-left:15px;
                                                    "
                                                >

                                                    <div style="
                                                        color:#ffffff;
                                                        font-size:23px;
                                                        font-weight:800;
                                                    ">
                                                        Pleiades Hotel
                                                    </div>

                                                    <div style="
                                                        color:#aab6cf;
                                                        font-size:13px;
                                                        margin-top:5px;
                                                    ">
                                                        Trải nghiệm nghỉ dưỡng hoàn hảo
                                                    </div>

                                                </td>

                                            </tr>

                                        </table>

                                    </td>

                                </tr>

                                <tr>

                                    <td style="
                                        padding:34px 34px 10px;
                                    ">

                                        <span style="
                                            display:inline-block;
                                            background:#e8faf8;
                                            color:#0f9f98;
                                            padding:7px 13px;
                                            border-radius:999px;
                                            font-size:11px;
                                            font-weight:800;
                                            letter-spacing:1px;
                                        ">
                                            %s
                                        </span>

                                        <h1 style="
                                            margin:17px 0 8px;
                                            color:#0f172f;
                                            font-size:27px;
                                            line-height:1.3;
                                        ">
                                            %s
                                        </h1>

                                        <p style="
                                            margin:0;
                                            color:#64748b;
                                            font-size:14px;
                                            line-height:1.7;
                                        ">
                                            %s
                                        </p>

                                    </td>

                                </tr>

                                <tr>

                                    <td style="
                                        padding:12px 34px 35px;
                                    ">

                                        %s

                                    </td>

                                </tr>

                                <tr>

                                    <td style="
                                        background:#f8fafc;
                                        border-top:1px solid #e5eaf2;
                                        padding:25px 34px;
                                    ">

                                        <div style="
                                            color:#0f172f;
                                            font-size:14px;
                                            font-weight:800;
                                        ">
                                            %s
                                        </div>

                                        <div style="
                                            margin-top:8px;
                                            color:#64748b;
                                            font-size:12px;
                                            line-height:1.8;
                                        ">
                                            Email: %s
                                        </div>

                                        <div style="
                                            margin-top:17px;
                                            padding-top:15px;
                                            border-top:1px solid #e5e7eb;
                                            color:#94a3b8;
                                            font-size:11px;
                                            text-align:center;
                                        ">
                                            Đây là email tự động từ Pleiades Hotel.
                                        </div>

                                    </td>

                                </tr>

                            </table>

                        </td>

                    </tr>

                </table>

                </body>

                </html>
                """.formatted(
                badge,
                title,
                description,
                content,
                HOTEL_NAME,
                HOTEL_EMAIL
        );
    }

    public static String bookingCreated(
            String hoTen,
            String soPhong,
            Date ngayNhan,
            Date ngayTra,
            String trangThai
    ) {
        return bookingCreated(
                hoTen,
                soPhong,
                ngayNhan,
                ngayTra,
                trangThai,
                1,
                0,
                null
        );
    }

    public static String bookingCreated(
            String hoTen,
            String soPhong,
            Date ngayNhan,
            Date ngayTra,
            String trangThai,
            int soNguoiLon,
            int soTreEm,
            String yeuCauDacBiet
    ) {

        String rows =
                row(
                        "Phòng",
                        soPhong
                )
                +
                row(
                        "Ngày nhận phòng",
                        date(ngayNhan)
                )
                +
                row(
                        "Ngày trả phòng",
                        date(ngayTra)
                )
                +
                row(
                        "Số khách",
                        soNguoiLon + " người lớn, " + soTreEm + " trẻ em"
                )
                +
                (yeuCauDacBiet != null && !yeuCauDacBiet.isBlank()
                    ? row("Yêu cầu đặc biệt", yeuCauDacBiet)
                    : "")
                +
                row(
                        "Trạng thái",
                        "<span style='color:#d97706;'>" + trangThai + "</span>"
                );

        String content = """

                <p style="
                    margin-top:0;
                    font-size:15px;
                    line-height:1.7;
                ">
                    Xin chào <b>%s</b>,
                </p>

                <p style="
                    color:#64748b;
                    font-size:14px;
                    line-height:1.7;
                ">
                    Bạn đã gửi yêu cầu đặt phòng thành công.
                    Pleiades Hotel đã tiếp nhận thông tin đặt phòng của bạn.
                </p>

                %s

                <div style="
                    margin-top:22px;
                    padding:16px 18px;
                    background:#e8faf8;
                    border-left:4px solid #29d3c5;
                    border-radius:8px;
                    color:#0f766e;
                    font-size:13px;
                    line-height:1.7;
                ">
                    %s
                </div>

                """.formatted(
                hoTen,
                infoBox(rows),
                "Chờ đặt cọc".equals(trangThai)
                    ? "Đơn đặt phòng cách ngày hiện tại từ 30 ngày trở lên. Vui lòng thanh toán tiền cọc để đơn được chuyển sang chờ xác nhận. Trước khi thanh toán cọc, bạn vẫn có thể hủy đơn."
                    : "Đơn đặt phòng hiện đang chờ xác nhận. Chúng tôi sẽ gửi email cho bạn khi đơn được xác nhận."
        );

        return layout(
                "ĐẶT PHÒNG",
                "Yêu cầu đặt phòng đã được gửi",
                "Cảm ơn bạn đã lựa chọn Pleiades Hotel.",
                content
        );
    }

    public static String bookingConfirmed(
            DatPhong booking
    ) {

        String rows =
                row(
                        "Mã đặt phòng",
                        "#" + booking.getId()
                )
                +
                row(
                        "Phòng",
                        booking.getSoPhong()
                )
                +
                row(
                        "Loại phòng",
                        booking.getTenLoai()
                )
                +
                row(
                        "Ngày nhận phòng",
                        date(booking.getNgayNhan())
                )
                +
                row(
                        "Ngày trả phòng",
                        date(booking.getNgayTra())
                )
                +
                row(
                        "Trạng thái",
                        "<span style='color:#0f9f98;'>Đã xác nhận</span>"
                );

        String content = """

                <p style="
                    margin-top:0;
                    font-size:15px;
                    line-height:1.7;
                ">
                    Xin chào <b>%s</b>,
                </p>

                <p style="
                    color:#64748b;
                    font-size:14px;
                    line-height:1.7;
                ">
                    Đơn đặt phòng của bạn đã được khách sạn xác nhận thành công.
                </p>

                %s

                <div style="
                    margin-top:22px;
                    padding:16px 18px;
                    background:#e8faf8;
                    border-radius:8px;
                    color:#0f766e;
                    font-size:13px;
                    line-height:1.7;
                ">
                    Vui lòng đến khách sạn đúng ngày nhận phòng
                    và mang theo giấy tờ tùy thân để làm thủ tục.
                </div>

                """.formatted(
                booking.getHoTenKhach(),
                infoBox(rows)
        );

        return layout(
                "XÁC NHẬN",
                "Đặt phòng đã được xác nhận",
                "Phòng của bạn đã được Pleiades Hotel xác nhận.",
                content
        );
    }

    public static String bookingCancelled(
            DatPhong booking
    ) {

        String rows =
                row(
                        "Mã đặt phòng",
                        "#" + booking.getId()
                )
                +
                row(
                        "Phòng",
                        booking.getSoPhong()
                )
                +
                row(
                        "Ngày nhận phòng",
                        date(booking.getNgayNhan())
                )
                +
                row(
                        "Ngày trả phòng",
                        date(booking.getNgayTra())
                )
                +
                row(
                        "Trạng thái",
                        "<span style='color:#dc2626;'>Đã hủy</span>"
                );

        String content = """

                <p style="
                    margin-top:0;
                    font-size:15px;
                    line-height:1.7;
                ">
                    Xin chào <b>%s</b>,
                </p>

                <p style="
                    color:#64748b;
                    font-size:14px;
                    line-height:1.7;
                ">
                    Đơn đặt phòng của bạn đã được hủy thành công.
                </p>

                %s

                <p style="
                    margin-top:22px;
                    color:#64748b;
                    font-size:14px;
                    line-height:1.7;
                ">
                    Cảm ơn bạn đã quan tâm đến Pleiades Hotel.
                    Hy vọng chúng tôi sẽ có cơ hội phục vụ bạn trong lần tiếp theo.
                </p>

                """.formatted(
                booking.getHoTenKhach(),
                infoBox(rows)
        );

        return layout(
                "HỦY ĐƠN",
                "Đặt phòng đã được hủy",
                "Thông tin đơn đặt phòng vừa được cập nhật.",
                content
        );
    }

    public static String checkIn(
            DatPhong booking
    ) {

        String rows =
                row(
                        "Mã đặt phòng",
                        "#" + booking.getId()
                )
                +
                row(
                        "Phòng",
                        booking.getSoPhong()
                )
                +
                row(
                        "Loại phòng",
                        booking.getTenLoai()
                )
                +
                row(
                        "Ngày nhận phòng",
                        date(booking.getNgayNhan())
                )
                +
                row(
                        "Ngày trả phòng",
                        date(booking.getNgayTra())
                )
                +
                row(
                        "Trạng thái",
                        "<span style='color:#0f9f98;'>Đã nhận phòng</span>"
                );

        String content = """

                <p style="
                    margin-top:0;
                    font-size:15px;
                    line-height:1.7;
                ">
                    Xin chào <b>%s</b>,
                </p>

                <p style="
                    color:#64748b;
                    font-size:14px;
                    line-height:1.7;
                ">
                    Bạn đã hoàn tất thủ tục nhận phòng tại Pleiades Hotel.
                </p>

                %s

                <div style="
                    margin-top:22px;
                    padding:18px;
                    background:#0f172f;
                    border-radius:12px;
                ">

                    <div style="
                        color:#29d3c5;
                        font-size:15px;
                        font-weight:800;
                    ">
                        Chúc bạn có kỳ nghỉ tuyệt vời!
                    </div>

                    <div style="
                        margin-top:7px;
                        color:#cbd5e1;
                        font-size:13px;
                        line-height:1.7;
                    ">
                        Nếu cần hỗ trợ trong thời gian lưu trú,
                        vui lòng liên hệ với lễ tân khách sạn.
                    </div>

                </div>

                """.formatted(
                booking.getHoTenKhach(),
                infoBox(rows)
        );

        return layout(
                "CHECK-IN",
                "Chào mừng đến Pleiades Hotel",
                "Thủ tục nhận phòng của bạn đã hoàn tất.",
                content
        );
    }

    public static String checkOut(
            DatPhong booking,
            BigDecimal tienPhong,
            BigDecimal tienDichVu,
            BigDecimal tongTien
    ) {
        return checkOut(
                booking,
                tienPhong,
                tienDichVu,
                BigDecimal.ZERO,
                tongTien,
                java.util.Collections.emptyList()
        );
    }

    public static String checkOut(
            DatPhong booking,
            BigDecimal tienPhong,
            BigDecimal tienDichVu,
            BigDecimal tienCoc,
            BigDecimal tongTien,
            List<SuDungDichVu> dichVuDaDung
    ) {

        String rows =
                row(
                        "Phòng",
                        booking.getSoPhong()
                )
                +
                row(
                        "Ngày nhận phòng",
                        date(booking.getNgayNhan())
                )
                +
                row(
                        "Ngày trả phòng",
                        date(booking.getNgayTra())
                )
                +
                row(
                        "Tiền phòng",
                        money(tienPhong)
                )
                +
                row(
                        "Tiền dịch vụ",
                        money(tienDichVu)
                )
                +
                (tienCoc != null && tienCoc.signum() > 0
                    ? row("Tiền cọc đã thanh toán", "- " + money(tienCoc))
                    : "")
                +
                serviceRows(dichVuDaDung)
                +
                row(
                        "Tổng thanh toán",
                        "<span style='color:#0f9f98;font-size:17px;'>"
                                + money(tongTien)
                                + "</span>"
                );

        String content = """

                <p style="
                    margin-top:0;
                    font-size:15px;
                    line-height:1.7;
                ">
                    Xin chào <b>%s</b>,
                </p>

                <p style="
                    color:#64748b;
                    font-size:14px;
                    line-height:1.7;
                ">
                    Bạn đã hoàn tất thủ tục trả phòng tại Pleiades Hotel.
                    Dưới đây là tổng hợp chi phí lưu trú và các dịch vụ đã sử dụng.
                </p>

                %s

                <div style="
                    margin-top:22px;
                    padding:16px 18px;
                    background:#fff7ed;
                    border-radius:8px;
                    color:#9a3412;
                    font-size:13px;
                    line-height:1.7;
                ">
                    Khoản thanh toán đã được xác nhận và thủ tục trả phòng đã hoàn tất.
                    Cảm ơn bạn đã lựa chọn Pleiades Hotel.
                </div>

                <p style="
                    margin-top:22px;
                    color:#64748b;
                    font-size:14px;
                    line-height:1.7;
                ">
                    Cảm ơn bạn đã sử dụng dịch vụ của Pleiades Hotel.
                    Hẹn gặp lại bạn trong lần tới!
                </p>

                """.formatted(
                booking.getHoTenKhach(),
                infoBox(rows)
        );

        return layout(
                "CHECK-OUT",
                "Trả phòng thành công",
                "Cảm ơn bạn đã lưu trú tại Pleiades Hotel.",
                content
        );
    }

    public static String paymentRequiredBeforeCheckOut(
            DatPhong booking,
            BigDecimal tienPhong,
            BigDecimal tienDichVu,
            BigDecimal tienCoc,
            BigDecimal tongTien
    ) {
        return paymentRequiredBeforeCheckOut(
                booking,
                tienPhong,
                tienDichVu,
                tienCoc,
                tongTien,
                java.util.Collections.emptyList()
        );
    }

    public static String paymentRequiredBeforeCheckOut(
            DatPhong booking,
            BigDecimal tienPhong,
            BigDecimal tienDichVu,
            BigDecimal tienCoc,
            BigDecimal tongTien,
            List<SuDungDichVu> dichVuDaDung
    ) {
        String rows =
                row("Phòng", booking.getSoPhong())
                + row("Ngày nhận phòng", date(booking.getNgayNhan()))
                + row("Ngày trả phòng", date(booking.getNgayTra()))
                + row("Tiền phòng", money(tienPhong))
                + row("Tiền dịch vụ", money(tienDichVu))
                + (tienCoc != null && tienCoc.signum() > 0
                    ? row("Tiền cọc đã thanh toán", "- " + money(tienCoc)) : "")
                + serviceRows(dichVuDaDung)
                + row("Số tiền cần thanh toán",
                        "<span style='color:#d97706;font-size:17px;'>" + money(tongTien) + "</span>");

        String content = """
                <p style="margin-top:0;font-size:15px;line-height:1.7;">
                    Xin chào <b>%s</b>,
                </p>
                <p style="color:#64748b;font-size:14px;line-height:1.7;">
                    Pleiades Hotel đã tiếp nhận yêu cầu trả phòng của bạn. Tuy nhiên, hóa đơn của đơn đặt phòng này vẫn chưa được thanh toán.
                </p>
                %s
                <div style="margin-top:22px;padding:16px 18px;background:#fff7ed;border-radius:8px;color:#9a3412;font-size:13px;line-height:1.7;">
                    Vui lòng hoàn tất thanh toán hóa đơn trước khi thực hiện trả phòng. Phòng chỉ được xác nhận trả và chuyển về trạng thái trống sau khi thanh toán thành công.
                </div>
                <p style="margin-top:22px;color:#64748b;font-size:14px;line-height:1.7;">
                    Nếu bạn đã thanh toán, vui lòng liên hệ lễ tân để được kiểm tra và xác nhận.
                </p>
                """.formatted(booking.getHoTenKhach(), infoBox(rows));

        return layout(
                "YÊU CẦU THANH TOÁN",
                "Vui lòng thanh toán trước khi trả phòng",
                "Hóa đơn của bạn cần được hoàn tất trước khi trả phòng.",
                content
        );
    }

    public static String depositSuccess(
            DatPhong booking,
            String phuongThuc,
            BigDecimal tienCoc
    ) {
        String rows =
                row("Mã đặt phòng", "#" + booking.getId())
                + row("Phòng", booking.getSoPhong())
                + row("Ngày nhận phòng", date(booking.getNgayNhan()))
                + row("Ngày trả phòng", date(booking.getNgayTra()))
                + row("Phương thức", phuongThuc)
                + row("Tiền cọc đã thanh toán",
                        "<span style='color:#0f9f98;font-size:18px;'>" + money(tienCoc) + "</span>")
                + row("Trạng thái", "<span style='color:#d97706;'>Chờ xác nhận</span>");

        String content = """
                <p style="margin-top:0;font-size:15px;line-height:1.7;">
                    Xin chào <b>%s</b>,
                </p>
                <p style="color:#64748b;font-size:14px;line-height:1.7;">
                    Pleiades Hotel đã ghi nhận tiền đặt cọc cho đơn đặt phòng của bạn.
                </p>
                %s
                <div style="margin-top:22px;padding:16px 18px;background:#e8faf8;border-radius:8px;color:#0f766e;font-size:13px;line-height:1.7;">
                    Khoản đặt cọc đã được ghi nhận và sẽ được trừ vào số tiền thanh toán còn lại khi bạn hoàn tất lưu trú. Đơn hiện đang chờ khách sạn xác nhận.
                </div>
                """.formatted(booking.getHoTenKhach(), infoBox(rows));

        return layout(
                "ĐẶT CỌC",
                "Thanh toán tiền cọc thành công",
                "Pleiades Hotel đã ghi nhận khoản đặt cọc của bạn.",
                content
        );
    }

    public static String paymentSuccess(
            DatPhong booking,
            String phuongThuc,
            BigDecimal tongTien
    ) {
        return paymentSuccess(booking, phuongThuc, tongTien, java.util.Collections.emptyList());
    }

    private static String serviceRows(List<SuDungDichVu> services) {
        if (services == null || services.isEmpty()) {
            return "";
        }

        StringBuilder html = new StringBuilder();
        html.append(row("Dịch vụ đã sử dụng", "<b>Chi tiết bên dưới</b>"));

        for (SuDungDichVu service : services) {
            html.append(
                    row(
                            service.getTenDV() + " × " + service.getSoLuong(),
                            money(BigDecimal.valueOf(service.getThanhTien()))
                    )
            );
        }

        return html.toString();
    }

    public static String paymentSuccess(
            DatPhong booking,
            String phuongThuc,
            BigDecimal tongTien,
            List<SuDungDichVu> dichVuDaDung
    ) {

        String rows =
                row(
                        "Mã đặt phòng",
                        "#" + booking.getId()
                )
                +
                row(
                        "Phòng",
                        booking.getSoPhong()
                )
                +
                row(
                        "Ngày nhận phòng",
                        date(booking.getNgayNhan())
                )
                +
                row(
                        "Ngày trả phòng",
                        date(booking.getNgayTra())
                )
                +
                row(
                        "Phương thức",
                        phuongThuc
                )
                +
                (booking.getTienCoc() != null && booking.getTienCoc().signum() > 0
                    ? row("Tiền cọc đã thanh toán", "- " + money(booking.getTienCoc()))
                    : "")
                +
                row(
                        "Số tiền thanh toán",
                        "<span style='color:#0f9f98;font-size:18px;'>"
                                + money(tongTien)
                                + "</span>"
                )
                +
                serviceRows(dichVuDaDung)
                +
                row(
                        "Trạng thái",
                        "<span style='color:#0f9f98;'>Đã thanh toán</span>"
                );

        String content = """

                <p style="
                    margin-top:0;
                    font-size:15px;
                    line-height:1.7;
                ">
                    Xin chào <b>%s</b>,
                </p>

                <p style="
                    color:#64748b;
                    font-size:14px;
                    line-height:1.7;
                ">
                    Pleiades Hotel đã xác nhận thanh toán của bạn thành công.
                </p>

                %s

                <div style="
                    margin-top:22px;
                    padding:16px 18px;
                    background:#e8faf8;
                    border-radius:8px;
                    color:#0f766e;
                    font-size:13px;
                    line-height:1.7;
                ">
                    Giao dịch đã được ghi nhận thành công.
                    Bạn không cần thực hiện thêm thao tác thanh toán cho hóa đơn này.
                </div>

                """.formatted(
                booking.getHoTenKhach(),
                infoBox(rows)
        );

        return layout(
                "THANH TOÁN",
                "Thanh toán thành công",
                "Giao dịch của bạn đã được xác nhận.",
                content
        );
    }
}