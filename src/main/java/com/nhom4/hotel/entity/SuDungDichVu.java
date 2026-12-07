package com.nhom4.hotel.entity;

import java.sql.Timestamp;

public class SuDungDichVu {
    private int maSDDV;
    private int maDatPhong;
    private int maDV;
    private String tenDV;
    private int soLuong;
    private double thanhTien;
    private Timestamp ngaySuDung;

    public SuDungDichVu() {
    }

    public SuDungDichVu(int maSDDV, int maDatPhong, int maDV, int soLuong, double thanhTien, Timestamp ngaySuDung) {
        this.maSDDV = maSDDV;
        this.maDatPhong = maDatPhong;
        this.maDV = maDV;
        this.soLuong = soLuong;
        this.thanhTien = thanhTien;
        this.ngaySuDung = ngaySuDung;
    }

    public int getMaSDDV() {
        return maSDDV;
    }

    public void setMaSDDV(int maSDDV) {
        this.maSDDV = maSDDV;
    }

    public int getMaDatPhong() {
        return maDatPhong;
    }

    public void setMaDatPhong(int maDatPhong) {
        this.maDatPhong = maDatPhong;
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

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public double getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(double thanhTien) {
        this.thanhTien = thanhTien;
    }

    public Timestamp getNgaySuDung() {
        return ngaySuDung;
    }

    public void setNgaySuDung(Timestamp ngaySuDung) {
        this.ngaySuDung = ngaySuDung;
    }
}