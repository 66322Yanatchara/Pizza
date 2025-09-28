package com.example.pizza;

import java.time.LocalDate;
import java.util.*;

public class Order {
    // ช่องทางการสั่ง (กินที่ร้าน หรือ เอากลับบ้าน)
    public enum Channel { DINE_IN, TAKE_OUT }

    // ---------- ฟิลด์หลัก ----------
    private final LocalDate orderDate;       // วันที่สั่งซื้อ
    private final Channel channel;           // ช่องทาง (กินที่ร้าน/กลับบ้าน)
    private final Customer customer;         // ลูกค้าที่ทำการสั่งซื้อ
    private final List<OrderItem> items = new ArrayList<>(); // รายการสินค้าในออเดอร์
    private boolean joinMembershipThisOrder = false; // สมัครสมาชิกในออเดอร์นี้หรือไม่

    // ---------- ส่วนลด/โปรโมชั่นที่คำนวณได้ ----------
    private double foodDiscount;             // ส่วนลดจากอาหาร
    private double drinkDiscount;            // ส่วนลดจากเครื่องดื่ม
    private double birthdayExtraDiscount;    // ส่วนลดพิเศษวันเกิด
    private boolean gotWednesdayPizza;       // โปรพิเศษพิซซ่าวันพุธ

    // ---------- Constructor ----------
    public Order(LocalDate orderDate, Channel channel, Customer customer) {
        this.orderDate = orderDate;
        this.channel = channel;
        this.customer = customer;
    }

    // ---------- Getter ----------
    public LocalDate getOrderDate() { return orderDate; }
    public Channel getChannel() { return channel; }
    public Customer getCustomer() { return customer; }
    public List<OrderItem> getItems() { return items; }

    // ---------- การเพิ่มสินค้า ----------
    public void add(Product p, int qty) {
        // ถ้าใน list มีสินค้าตัวนี้แล้ว → เพิ่มจำนวน
        for (OrderItem it : items) {
            if (it.getProduct().getCode().equals(p.getCode())) {
                it.addQty(qty);
                return;
            }
        }
        // ถ้ายังไม่มี → เพิ่มเป็นรายการใหม่
        items.add(new OrderItem(p, qty));
    }

    // ---------- จัดการสถานะการสมัครสมาชิก ----------
    public boolean isJoinMembershipThisOrder() { return joinMembershipThisOrder; }
    public void setJoinMembershipThisOrder(boolean flag) { this.joinMembershipThisOrder = flag; }

    // ---------- คำนวณยอดย่อย ----------
    public double getSubtotalFood() {
        // รวมราคาสินค้าทั้งหมดที่ไม่ใช่เครื่องดื่ม
        return items.stream()
                .filter(it -> it.getProduct().getCategory() != Product.Category.DRINK)
                .mapToDouble(OrderItem::getSubtotal).sum();
    }

    public double getSubtotalDrink() {
        // รวมราคาสินค้าประเภทเครื่องดื่ม
        return items.stream()
                .filter(it -> it.getProduct().getCategory() == Product.Category.DRINK)
                .mapToDouble(OrderItem::getSubtotal).sum();
    }

    public double getSubtotalAll() {
        // รวมราคาสินค้าทั้งหมด
        return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    // ---------- Setter สำหรับโปรโมชั่น ----------
    public void setFoodDiscount(double v) { this.foodDiscount = v; }
    public void setDrinkDiscount(double v) { this.drinkDiscount = v; }
    public void setBirthdayExtraDiscount(double v) { this.birthdayExtraDiscount = v; }
    public void setGotWednesdayPizza(boolean v) { this.gotWednesdayPizza = v; }

    // ---------- Getter สำหรับโปรโมชั่น ----------
    public double getFoodDiscount() { return foodDiscount; }
    public double getDrinkDiscount() { return drinkDiscount; }
    public double getBirthdayExtraDiscount() { return birthdayExtraDiscount; }
    public boolean isGotWednesdayPizza() { return gotWednesdayPizza; }

    // ---------- ค่าใช้จ่ายสมาชิก ----------
    public double getMembershipFee() {
        if (!joinMembershipThisOrder) return 0.0;  // ถ้าไม่ได้สมัคร → ไม่คิดเงิน
        Membership m = customer.getMembership();
        // ถ้าไม่มีสมาชิก → ค่าแรกเข้า 100 บาท, ถ้ามีแล้ว → ใช้ค่าที่กำหนดใน Membership
        return (m == null) ? 100.0 : m.getJoinFeeBaht();
    }

    // ---------- ยอดรวมสุทธิ ----------
    public double getGrandTotal() {
        double subtotal = getSubtotalAll();   // ยอดรวมก่อนลด
        double discount = foodDiscount + drinkDiscount + birthdayExtraDiscount; // รวมส่วนลด
        return subtotal - discount + getMembershipFee(); // รวมสุทธิ
    }
}
