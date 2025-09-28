package com.example.pizza;

public class Product {
    // ---------- ประเภทสินค้า ----------
    public enum Category { PIZZA, SIDE, DRINK }
    // PIZZA = พิซซ่า, SIDE = อาหารทานเล่น, DRINK = เครื่องดื่ม

    // ---------- ฟิลด์ ----------
    private final String code;       // รหัสสินค้า (เช่น P001, D002)
    private final String nameTh;     // ชื่อสินค้า (ภาษาไทย)
    private final double price;      // ราคาสินค้า (บาท)
    private final Category category; // ประเภทสินค้า

    // ---------- Constructor ----------
    public Product(String code, String nameTh, double price, Category category) {
        this.code = code;            // กำหนดรหัสสินค้า
        this.nameTh = nameTh;        // กำหนดชื่อสินค้า
        this.price = price;          // กำหนดราคา
        this.category = category;    // กำหนดประเภทสินค้า
    }

    // ---------- Getter ----------
    public String getCode() { return code; }          // คืนค่ารหัสสินค้า
    public String getNameTh() { return nameTh; }      // คืนค่าชื่อสินค้า
    public double getPrice() { return price; }        // คืนค่าราคา
    public Category getCategory() { return category; }// คืนค่าประเภทสินค้า

    // ---------- แสดงข้อความแทนสินค้า ----------
    @Override
    public String toString() {
        // ตัวอย่าง: "P001 - พิซซ่าฮาวายเอี้ยน (299.00)"
        return code + " - " + nameTh + " (" + String.format("%.2f", price) + ")";
    }
}
