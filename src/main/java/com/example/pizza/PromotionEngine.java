package com.example.pizza;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class PromotionEngine {

    // เมธอดหลัก: ใช้คำนวณโปรโมชั่นทั้งหมดแล้วบันทึกลงใน Order
    public void applyAll(Order order) {
        LocalDate d = order.getOrderDate();      // วันที่สั่งซื้อ
        Customer c = order.getCustomer();        // ลูกค้าที่สั่ง
        boolean activeMember = c.isMemberActive(d);  // เป็นสมาชิกที่ยัง active ไหม
        boolean isBirthday = c.isBirthday(d);        // วันนี้ตรงกับวันเกิดหรือเปล่า

        double food = order.getSubtotalFood();   // ยอดรวมอาหาร (ไม่รวมเครื่องดื่ม)
        double drink = order.getSubtotalDrink(); // ยอดรวมเครื่องดื่ม

        // ส่วนลดเริ่มต้น
        double foodDiscount = 0.0;
        double drinkDiscount = 0.0;
        double birthdayExtra = 0.0;

        // ---------- โปรโมชั่นสมาชิก ----------
        if (activeMember) {
            if (isBirthday) {
                // ถ้าเป็นวันเกิด → ลด 15% ทั้งอาหารและเครื่องดื่ม
                birthdayExtra = (food + drink) * 0.15;
            } else {
                // ถ้าเป็นสมาชิกปกติ (ไม่ใช่วันเกิด) → ลด 10% เฉพาะอาหาร
                foodDiscount = food * 0.10;
            }
        }

        // บันทึกส่วนลดต่าง ๆ ลงใน order (ปัดทศนิยม 2 ตำแหน่ง)
        order.setFoodDiscount(round2(foodDiscount));
        order.setDrinkDiscount(round2(drinkDiscount));
        order.setBirthdayExtraDiscount(round2(birthdayExtra));

        // ---------- โปรโมชั่นวันพุธ ----------
        // เงื่อนไข:
        // - วันพุธ
        // - กินที่ร้าน (DINE_IN)
        // - ยอดก่อนลด >= 1000 บาท
        // ⇒ ได้พิซซ่าฮาวายเอี้ยนฟรี 1 ถาด (มูลค่า 128 บาท)
        boolean wed = d.getDayOfWeek() == DayOfWeek.WEDNESDAY;
        double totalBeforeDiscount = order.getSubtotalAll(); // ยอดรวมก่อนลด
        boolean qualifies = wed
                && order.getChannel() == Order.Channel.DINE_IN
                && totalBeforeDiscount >= 1000.0;

        order.setGotWednesdayPizza(qualifies); // บันทึกว่าได้โปรนี้หรือไม่
    }

    // helper: ปัดเศษทศนิยม 2 ตำแหน่ง
    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
