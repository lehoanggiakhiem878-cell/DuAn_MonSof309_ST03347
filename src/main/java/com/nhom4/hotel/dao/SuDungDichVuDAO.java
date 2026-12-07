package com.nhom4.hotel.dao;

import com.nhom4.hotel.entity.SuDungDichVu;
import com.nhom4.hotel.util.JdbcUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SuDungDichVuDAO {

    // Thêm dịch vụ phát sinh cho phòng/đơn đặt phòng
    public boolean insertSuDungDichVu(SuDungDichVu sddv) {
        String sql = "INSERT INTO SuDungDichVu (MaDatPhong, MaDV, SoLuong, ThanhTien, NgaySuDung) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = JdbcUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sddv.getMaDatPhong());
            ps.setInt(2, sddv.getMaDV());
            ps.setInt(3, sddv.getSoLuong());
            ps.setDouble(4, sddv.getThanhTien());
            ps.setTimestamp(5, sddv.getNgaySuDung());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Lấy danh sách dịch vụ theo mã đặt phòng (phục vụ lúc tính tiền/trả phòng)
    public List<SuDungDichVu> getByDatPhong(int maDatPhong) {
        List<SuDungDichVu> list = new ArrayList<>();
        String sql = "SELECT s.*, d.TenDV FROM SuDungDichVu s JOIN DichVu d ON s.MaDV = d.MaDV WHERE s.MaDatPhong = ? ORDER BY s.NgaySuDung";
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
    
    /**
     * Lấy danh sách dịch vụ đã sử dụng của một đơn đặt phòng.
     * Dùng chung cho trang thanh toán, hóa đơn và email xác nhận thanh toán.
     */
    public List<SuDungDichVu> getListSuDungDichVuByDatPhongId(int maDatPhong) {
        return getByDatPhong(maDatPhong);
    }
}
