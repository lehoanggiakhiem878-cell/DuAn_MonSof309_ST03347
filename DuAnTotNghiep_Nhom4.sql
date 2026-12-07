USE master;
GO

-- Chuẩn bị database
ALTER DATABASE model SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
GO

ALTER DATABASE model SET MULTI_USER;
GO

-- Xóa database cũ nếu đã tồn tại
IF DB_ID('DuAnTotNghiep_Nhom4') IS NOT NULL
BEGIN
    ALTER DATABASE DuAnTotNghiep_Nhom4 SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE DuAnTotNghiep_Nhom4;
END
GO

-- Tạo database mới
CREATE DATABASE DuAnTotNghiep_Nhom4;
GO

USE DuAnTotNghiep_Nhom4;
GO


/*==============================================================*/
/* TẠO CÁC BẢNG DỮ LIỆU                                        */
/*==============================================================*/

-- Bảng người dùng
CREATE TABLE NguoiDung(
    id INT IDENTITY PRIMARY KEY,
    ho_ten NVARCHAR(100) NOT NULL,
    email NVARCHAR(150) UNIQUE NOT NULL,
    mat_khau NVARCHAR(255) NOT NULL,
    so_dien_thoai NVARCHAR(20),
    vai_tro NVARCHAR(30) NOT NULL,
    trang_thai BIT NOT NULL DEFAULT 1,
    CHECK(vai_tro IN (N'Khách hàng', N'Lễ tân', N'Quản lý'))
);
GO

-- Bảng loại phòng
CREATE TABLE LoaiPhong(
    id INT IDENTITY PRIMARY KEY,
    ten_loai NVARCHAR(100),
    mo_ta NVARCHAR(255),
    suc_chua INT,
    gia_co_ban DECIMAL(18,2),
    trang_thai BIT DEFAULT 1
);
GO

-- Bảng phòng
CREATE TABLE Phong(
    id INT IDENTITY PRIMARY KEY,
    so_phong NVARCHAR(20) UNIQUE,
    loai_phong_id INT NOT NULL,
    gia_phong DECIMAL(18,2),
    trang_thai NVARCHAR(30) DEFAULT N'Trống',
    ghi_chu NVARCHAR(255),

    FOREIGN KEY(loai_phong_id) REFERENCES LoaiPhong(id)
);
GO

-- Bảng đặt phòng
CREATE TABLE DatPhong(
    id INT IDENTITY PRIMARY KEY,
    khach_hang_id INT NOT NULL,
    phong_id INT NOT NULL,
    ngay_nhan DATE NOT NULL,
    ngay_tra DATE NOT NULL,
    trang_thai NVARCHAR(30),

    -- Thông tin tiền đặt cọc
    tien_coc DECIMAL(18,2) NOT NULL DEFAULT 0,
    da_dat_coc BIT NOT NULL DEFAULT 0,

    so_nguoi_lon INT NOT NULL DEFAULT 1,
    so_tre_em INT NOT NULL DEFAULT 0,
    yeu_cau_dac_biet NVARCHAR(500) NULL,

    ngay_tao DATETIME DEFAULT GETDATE(),

    FOREIGN KEY(khach_hang_id) REFERENCES NguoiDung(id),
    FOREIGN KEY(phong_id) REFERENCES Phong(id),

    -- Ngày trả phải sau ngày nhận
    CHECK (ngay_tra > ngay_nhan),

    -- Tiền cọc không được âm
    CHECK (tien_coc >= 0),
    CHECK (so_nguoi_lon >= 1),
    CHECK (so_tre_em >= 0)
);
GO

-- Bảng hóa đơn
CREATE TABLE HoaDon(
    id INT IDENTITY PRIMARY KEY,
    dat_phong_id INT NOT NULL,
    nhan_vien_id INT NULL,
    ngay_lap DATETIME DEFAULT GETDATE(),
    tong_tien DECIMAL(18,2),
    phuong_thuc NVARCHAR(50),
    trang_thai NVARCHAR(30),

    FOREIGN KEY(dat_phong_id) REFERENCES DatPhong(id),
    FOREIGN KEY(nhan_vien_id) REFERENCES NguoiDung(id),

    CHECK (tong_tien IS NULL OR tong_tien >= 0)
);
GO

-- Bảng dịch vụ
CREATE TABLE DichVu(
    MaDV INT IDENTITY PRIMARY KEY,
    TenDV NVARCHAR(100) NOT NULL,
    Gia DECIMAL(18,2) NOT NULL,
    MoTa NVARCHAR(255),
    HinhAnh NVARCHAR(255),

    -- Số lượng tối đa khách được đặt cho dịch vụ
    GioiHanSoLuong INT NOT NULL DEFAULT 10,

    CHECK (Gia >= 0),
    CHECK (GioiHanSoLuong >= 1)
);
GO

-- Bảng sử dụng dịch vụ
CREATE TABLE SuDungDichVu(
    MaSDDV INT IDENTITY PRIMARY KEY,
    MaDatPhong INT NOT NULL,
    MaDV INT NOT NULL,
    SoLuong INT NOT NULL DEFAULT 1,
    ThanhTien DECIMAL(18,2) NOT NULL,
    NgaySuDung DATETIME DEFAULT GETDATE(),

    FOREIGN KEY(MaDatPhong) REFERENCES DatPhong(id),
    FOREIGN KEY(MaDV) REFERENCES DichVu(MaDV),

    CHECK (SoLuong >= 1),
    CHECK (ThanhTien >= 0)
);
GO


/*==============================================================*/
/* DỮ LIỆU MẪU                                                  */
/*==============================================================*/

-- Dữ liệu người dùng
INSERT INTO NguoiDung
    (ho_ten, email, mat_khau, so_dien_thoai, vai_tro, trang_thai)
VALUES
(N'Quản lý', 'admin@hotel.vn', '123456', '0900000001', N'Quản lý', 1),
(N'Lễ tân 1', 'letan1@hotel.vn', '123456', '0900000002', N'Lễ tân', 1),
(N'Lễ tân 2', 'letan2@hotel.vn', '123456', '0900000003', N'Lễ tân', 1),
(N'Nguyễn Văn An', 'an@gmail.com', '123456', '0911111111', N'Khách hàng', 1),
(N'Trần Minh Quân', 'quan@gmail.com', '123456', '0911111112', N'Khách hàng', 1),
(N'Lê Thu Hà', 'ha@gmail.com', '123456', '0911111113', N'Khách hàng', 1),
(N'Phạm Quốc Bảo', 'bao@gmail.com', '123456', '0911111114', N'Khách hàng', 1),
(N'Hoàng Gia Huy', 'huy@gmail.com', '123456', '0911111115', N'Khách hàng', 1),
(N'Nguyễn Phương Linh', 'linh@gmail.com', '123456', '0911111116', N'Khách hàng', 1),
(N'Đỗ Hải Nam', 'nam@gmail.com', '123456', '0911111117', N'Khách hàng', 1),
(N'Vũ Minh Tâm', 'tam@gmail.com', '123456', '0911111118', N'Khách hàng', 1),
(N'Nguyễn Hoàng Long', 'long@gmail.com', '123456', '0911111119', N'Khách hàng', 1),
(N'Bùi Gia Hân', 'han@gmail.com', '123456', '0911111120', N'Khách hàng', 1);
GO


-- Dữ liệu loại phòng
INSERT INTO LoaiPhong
    (ten_loai, mo_ta, suc_chua, gia_co_ban, trang_thai)
VALUES
(N'Standard', N'Phòng nghỉ gọn gàng, đầy đủ tiện nghi cơ bản, phù hợp cho khách đi công tác hoặc lưu trú ngắn ngày.', 2, 450000, 1),
(N'Deluxe', N'Không gian rộng rãi, thiết kế hiện đại, phù hợp cho kỳ nghỉ cá nhân hoặc công tác dài ngày.', 2, 750000, 1),
(N'Family', N'Không gian thoải mái cho gia đình, bố trí tiện nghi phù hợp cho nhóm khách từ 3 đến 4 người.', 4, 1200000, 1),
(N'Suite', N'Phòng cao cấp với không gian nghỉ ngơi rộng rãi, phù hợp cho khách cần sự riêng tư và tiện nghi.', 2, 1800000, 1),
(N'President', N'Không gian lưu trú cao cấp với diện tích rộng, phù hợp cho khách ưu tiên sự riêng tư và trải nghiệm cao cấp.', 4, 3500000, 1);
GO


-- Dữ liệu phòng
INSERT INTO Phong
    (so_phong, loai_phong_id, gia_phong, trang_thai, ghi_chu)
VALUES
('101', 1, 450000, N'Trống', N'Tầng 1, thuận tiện di chuyển'),
('102', 1, 450000, N'Trống', N'Tầng 1, thuận tiện di chuyển'),
('103', 1, 450000, N'Đã đặt', N'Tầng 1, thuận tiện di chuyển'),
('104', 1, 450000, N'Đang sử dụng', N'Tầng 1, thuận tiện di chuyển'),

('201', 2, 750000, N'Trống', N'View thành phố'),
('202', 2, 750000, N'Trống', N'View thành phố'),
('203', 2, 790000, N'Đã đặt', N'Ban công'),
('204', 2, 790000, N'Bảo trì', N'Sửa máy lạnh'),

('301', 3, 1200000, N'Trống', N'Family'),
('302', 3, 1200000, N'Đang sử dụng', N'Family'),
('303', 3, 1250000, N'Trống', N'Family'),

('401', 4, 1800000, N'Trống', N'Suite'),
('402', 4, 1850000, N'Đã đặt', N'Suite'),

('501', 5, 3500000, N'Trống', N'President');
GO


-- Dữ liệu đặt phòng
INSERT INTO DatPhong
    (khach_hang_id, phong_id, ngay_nhan, ngay_tra, trang_thai)
VALUES
(4, 3, '2026-08-01', '2026-08-03', N'Chờ xác nhận'),
(5, 4, '2026-07-28', '2026-08-02', N'Đã nhận phòng'),
(6, 7, '2026-08-05', '2026-08-08', N'Đã xác nhận'),
(7, 10, '2026-07-20', '2026-07-25', N'Đã thanh toán'),
(8, 13, '2026-08-10', '2026-08-12', N'Đã xác nhận'),
(9, 1, '2026-08-15', '2026-08-18', N'Chờ xác nhận'),
(10, 2, '2026-08-20', '2026-08-22', N'Đã xác nhận'),
(11, 5, '2026-08-25', '2026-08-30', N'Đã hủy'),
(12, 6, '2026-09-01', '2026-09-05', N'Đã xác nhận'),
(13, 11, '2026-09-10', '2026-09-15', N'Chờ đặt cọc');
GO


-- Dữ liệu dịch vụ
-- GioiHanSoLuong là số lượng tối đa được phép đặt trong một lần
INSERT INTO DichVu
    (TenDV, Gia, MoTa, HinhAnh, GioiHanSoLuong)
VALUES
(N'Nước suối', 10000, N'Aquafina 500ml, phục vụ tại phòng.', 'service-1.svg', 10),
(N'Coca Cola', 18000, N'Coca-Cola lon 330ml, phục vụ tại phòng.', 'service-2.svg', 10),
(N'Pepsi', 18000, N'Pepsi lon 330ml, phục vụ tại phòng.', 'service-3.svg', 10),
(N'Bia Heineken', 35000, N'Heineken lon 330ml, phục vụ tại phòng theo quy định của khách sạn.', 'service-4.svg', 10),
(N'Khăn lạnh', 5000, N'Khăn lạnh dùng trong phòng hoặc khi đón khách.', 'service-5.svg', 10),
(N'Ăn sáng Buffet', 120000, N'Buffet sáng tại nhà hàng, phục vụ theo khung giờ quy định.', 'service-6.svg', 4),
(N'Giặt ủi', 50000, N'Giặt, sấy và gấp quần áo theo yêu cầu.', 'service-7.svg', 5),
(N'Massage', 400000, N'Massage thư giãn theo liệu trình, đặt trước với lễ tân.', 'service-8.svg', 2),
(N'Đưa đón sân bay', 250000, N'Xe 4 chỗ đưa đón sân bay theo lịch đặt trước.', 'service-9.svg', 1),
(N'Thuê xe máy', 180000, N'Thuê xe máy theo ngày, nhận và trả xe tại khách sạn.', 'service-10.svg', 2);
GO


-- Dữ liệu sử dụng dịch vụ
INSERT INTO SuDungDichVu
    (MaDatPhong, MaDV, SoLuong, ThanhTien)
VALUES
(2, 1, 2, 20000),
(2, 6, 2, 240000),
(2, 7, 1, 50000),
(4, 8, 1, 400000),
(4, 2, 3, 54000),
(5, 9, 1, 250000),
(6, 10, 2, 360000),
(7, 5, 4, 20000),
(8, 3, 2, 36000),
(10, 6, 3, 360000);
GO


-- Dữ liệu hóa đơn
INSERT INTO HoaDon
    (dat_phong_id, nhan_vien_id, ngay_lap, tong_tien, phuong_thuc, trang_thai)
VALUES
(4, 2, '2026-07-25', 6454000, N'Tiền mặt', N'Đã thanh toán'),
(2, 2, '2026-08-02', 2560000, N'Chuyển khoản', N'Đã thanh toán'),
(1, NULL, '2026-08-01', 900000, NULL, N'Chưa thanh toán'),
(3, NULL, '2026-08-08', 2370000, NULL, N'Chưa thanh toán');
GO


/*==============================================================*/
/* THỦ TỤC THỐNG KÊ                                             */
/*==============================================================*/

-- Thống kê số lượng đặt phòng theo trạng thái
CREATE PROCEDURE sp_ThongKeDatPhongTheoTrangThai
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        trang_thai,
        COUNT(*) AS so_luong
    FROM DatPhong
    GROUP BY trang_thai
    ORDER BY so_luong DESC;
END
GO


-- Thống kê doanh thu theo tháng của một năm
CREATE PROCEDURE sp_DoanhThuTheoThang
    @Nam INT
AS
BEGIN
    SET NOCOUNT ON;

    SELECT
        MONTH(ngay_lap) AS thang,
        SUM(tong_tien) AS doanh_thu
    FROM HoaDon
    WHERE YEAR(ngay_lap) = @Nam
      AND trang_thai = N'Đã thanh toán'
    GROUP BY MONTH(ngay_lap)
    ORDER BY thang;
END
GO


/*==============================================================*/
/* KIỂM TRA THỐNG KÊ                                            */
/*==============================================================*/

-- Kiểm tra thống kê đặt phòng
EXEC sp_ThongKeDatPhongTheoTrangThai;
GO

-- Kiểm tra thống kê doanh thu năm 2026
EXEC sp_DoanhThuTheoThang 2026;
GO