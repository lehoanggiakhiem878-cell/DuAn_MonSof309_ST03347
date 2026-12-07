package com.nhom4.hotel.entity;

public class DichVu {
    private int maDV;
    private String tenDV;
    private double gia;
    private String moTa;
    private String hinhAnh;
    private int gioiHanSoLuong = 10;

    public DichVu() {
    }

    public DichVu(int maDV, String tenDV, double gia, String moTa, String hinhAnh) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.gia = gia;
        this.moTa = moTa;
        this.hinhAnh = hinhAnh;
    }

    public int getMaDV() {
        return maDV;
    }

    public void setMaDV(int maDV) {
        this.maDV = maDV;
    }

    public String getTenDV() {
        return tenDV;
    }

    public void setTenDV(String tenDV) {
        this.tenDV = tenDV;
    }

    public double getGia() {
        return gia;
    }

    public void setGia(double gia) {
        this.gia = gia;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    public int getGioiHanSoLuong() { return gioiHanSoLuong; }
    public void setGioiHanSoLuong(int gioiHanSoLuong) { this.gioiHanSoLuong = gioiHanSoLuong; }
}