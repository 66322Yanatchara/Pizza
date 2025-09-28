package com.example.pizza;

public class OrderItem {
    // ---------- ฟิลด์ ----------
    private final Product product;  // สินค้าที่สั่ง (เชื่อมโยงกับ Product)
    private int qty;                // จำนวนที่สั่ง

    // ---------- Constructor ----------
    public OrderItem(Product product, int qty) {
        this.product = product;     // กำหนดสินค้า
        this.qty = qty;             // กำหนดจำนวน
    }

    // ---------- Getter ----------
    public Product getProduct() { return product; }   // คืนค่าสินค้า
    public int getQty() { return qty; }               // คืนค่าจำนวน

    // คำนวณราคารวมของสินค้านี้ (ราคาต่อชิ้น * จำนวน)
    public double getSubtotal() {
        return product.getPrice() * qty;
    }

    // ---------- Setter/Updater ----------
    // เพิ่มจำนวนสินค้าที่สั่ง (เช่น ถ้าสั่งเพิ่ม)
    public void addQty(int delta) {
        this.qty += delta;
    }
}
