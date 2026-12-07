package com.nhom4.hotel.entity;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class DatPhong {
    private int id;
    private int khachHangId;
    private int phongId;
    private Date ngayNhan;
    private Date ngayTra;
    private String trangThai;
    private Timestamp ngayTao;
    private String hoTenKhach;
    private String emailKhach;
    private String soPhong;
    private String tenLoai;
    private BigDecimal giaPhong;
    
 // Thông tin hóa đơn
    private Integer hoaDonId;
    private String hoaDonTrangThai;
    
    // Thêm trường tongTienDichVu phát sinh (khởi tạo mặc định = 0)
    private BigDecimal tongTienDichVu = BigDecimal.ZERO;
    private BigDecimal tienCoc = BigDecimal.ZERO;
    private boolean daDatCoc;
    private int soNguoiLon = 1;
    private int soTreEm = 0;
    private String yeuCauDacBiet;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getKhachHangId() { return khachHangId; }
    public void setKhachHangId(int khachHangId) { this.khachHangId = khachHangId; }
    public int getPhongId() { return phongId; }
    public void setPhongId(int phongId) { this.phongId = phongId; }
    public Date getNgayNhan() { return ngayNhan; }
    public void setNgayNhan(Date ngayNhan) { this.ngayNhan = ngayNhan; }
    public Date getNgayTra() { return ngayTra; }
    public void setNgayTra(Date ngayTra) { this.ngayTra = ngayTra; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }
    public String getHoTenKhach() { return hoTenKhach; }
    public void setHoTenKhach(String hoTenKhach) { this.hoTenKhach = hoTenKhach; }
    public String getEmailKhach() { return emailKhach; }
    public void setEmailKhach(String emailKhach) { this.emailKhach = emailKhach; }
    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }
    public String getTenLoai() { return tenLoai; }
    public void setTenLoai(String tenLoai) { this.tenLoai = tenLoai; }
    public BigDecimal getGiaPhong() { return giaPhong; }
    public void setGiaPhong(BigDecimal giaPhong) { this.giaPhong = giaPhong; }
    public Integer getHoaDonId() {
        return hoaDonId;
    }

    public void setHoaDonId(Integer hoaDonId) {
        this.hoaDonId = hoaDonId;
    }

    public String getHoaDonTrangThai() {
        return hoaDonTrangThai;
    }

    public void setHoaDonTrangThai(String hoaDonTrangThai) {
        this.hoaDonTrangThai = hoaDonTrangThai;
    }

    // Getter & Setter cho tongTienDichVu
    public BigDecimal getTongTienDichVu() { return tongTienDichVu; }
    public void setTongTienDichVu(BigDecimal tongTienDichVu) { this.tongTienDichVu = tongTienDichVu; }
    public BigDecimal getTienCoc() { return tienCoc; }
    public void setTienCoc(BigDecimal tienCoc) { this.tienCoc = tienCoc == null ? BigDecimal.ZERO : tienCoc; }
    public boolean isDaDatCoc() { return daDatCoc; }
    public void setDaDatCoc(boolean daDatCoc) { this.daDatCoc = daDatCoc; }

    public int getSoNguoiLon() { return soNguoiLon; }
    public void setSoNguoiLon(int soNguoiLon) { this.soNguoiLon = soNguoiLon; }
    public int getSoTreEm() { return soTreEm; }
    public void setSoTreEm(int soTreEm) { this.soTreEm = soTreEm; }
    public String getYeuCauDacBiet() { return yeuCauDacBiet; }
    public void setYeuCauDacBiet(String yeuCauDacBiet) { this.yeuCauDacBiet = yeuCauDacBiet; }
}