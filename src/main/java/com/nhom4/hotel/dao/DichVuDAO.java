package com.nhom4.hotel.dao;

import com.nhom4.hotel.entity.DichVu;
import com.nhom4.hotel.entity.SuDungDichVu;
import com.nhom4.hotel.util.JdbcUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DichVuDAO {

    // Lấy danh sách tất cả dịch vụ
    public List<DichVu> getAllDichVu() {
        List<DichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM DichVu";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DichVu dv = new DichVu();
                dv.setMaDV(rs.getInt("MaDV"));
                dv.setTenDV(rs.getString("TenDV"));
                dv.setGia(rs.getDouble("Gia"));
                dv.setMoTa(rs.getString("MoTa"));
                dv.setHinhAnh(rs.getString("HinhAnh"));
                dv.setGioiHanSoLuong(rs.getInt("GioiHanSoLuong"));
                list.add(dv);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm mới dịch vụ
    public boolean insertDichVu(DichVu dv) {
        String sql = "INSERT INTO DichVu (TenDV, Gia, MoTa, HinhAnh, GioiHanSoLuong) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dv.getTenDV());
            ps.setDouble(2, dv.getGia());
            ps.setString(3, dv.getMoTa());
            ps.setString(4, dv.getHinhAnh());
            ps.setInt(5, dv.getGioiHanSoLuong());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Cập nhật dịch vụ
    public boolean updateDichVu(DichVu dv) {
        String sql = "UPDATE DichVu SET TenDV = ?, Gia = ?, MoTa = ?, HinhAnh = ?, GioiHanSoLuong = ? WHERE MaDV = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dv.getTenDV());
            ps.setDouble(2, dv.getGia());
            ps.setString(3, dv.getMoTa());
            ps.setString(4, dv.getHinhAnh());
            ps.setInt(5, dv.getGioiHanSoLuong());
            ps.setInt(6, dv.getMaDV());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Xóa dịch vụ
    public boolean deleteDichVu(int maDV) {
        String sql = "DELETE FROM DichVu WHERE MaDV = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDV);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Tìm kiếm dịch vụ theo ID
    public DichVu getDichVuById(int maDV) {
        String sql = "SELECT * FROM DichVu WHERE MaDV = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DichVu dv = new DichVu();
                    dv.setMaDV(rs.getInt("MaDV"));
                    dv.setTenDV(rs.getString("TenDV"));
                    dv.setGia(rs.getDouble("Gia"));
                    dv.setMoTa(rs.getString("MoTa"));
                    dv.setHinhAnh(rs.getString("HinhAnh"));
                dv.setGioiHanSoLuong(rs.getInt("GioiHanSoLuong"));
                    return dv;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- Các hàm hỗ trợ CheckOutServlet ---

    // Tính tổng tiền dịch vụ phát sinh theo mã đặt phòng
    public double getTongTienDichVuByDatPhongId(int maDatPhong) {
        double tongTien = 0;
        String sql = "SELECT SUM(ThanhTien) AS TongTien FROM SuDungDichVu WHERE MaDatPhong = ?";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDatPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tongTien = rs.getDouble("TongTien");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tongTien;
    }

    // Lấy danh sách dịch vụ đã sử dụng theo mã đặt phòng
    public List<SuDungDichVu> getListSuDungDichVuByDatPhongId(int maDatPhong) {
        List<SuDungDichVu> list = new ArrayList<>();
        String sql = "SELECT s.*, d.TenDV FROM SuDungDichVu s " +
                     "JOIN DichVu d ON s.MaDV = d.MaDV " +
                     "WHERE s.MaDatPhong = ? ORDER BY s.NgaySuDung";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maDatPhong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SuDungDichVu sddv = new SuDungDichVu();
                    sddv.setMaSDDV(rs.getInt("MaSDDV"));
                    sddv.setMaDatPhong(rs.getInt("MaDatPhong"));
                    sddv.setMaDV(rs.getInt("MaDV"));
                    sddv.setTenDV(rs.getString("TenDV"));
                    sddv.setSoLuong(rs.getInt("SoLuong"));
                    sddv.setThanhTien(rs.getDouble("ThanhTien"));
                    sddv.setNgaySuDung(rs.getTimestamp("NgaySuDung"));
                    list.add(sddv);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}