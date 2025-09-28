package com.example.pizza;

import java.time.LocalDate;

public class Customer {
    // ---------- ฟิลด์ (ข้อมูลของลูกค้า) ----------
    private final String name;            // ชื่อลูกค้า
    private final LocalDate birthday;     // วันเกิดลูกค้า
    private Membership membership;        // ข้อมูลสมาชิก (อาจเป็น null ถ้าไม่ได้สมัคร)

    // ---------- Constructor ----------
    public Customer(String name, LocalDate birthday) {
        this.name = name;                 // กำหนดชื่อ
        this.birthday = birthday;         // กำหนดวันเกิด
    }

    // ---------- Getter & Setter ----------
    public String getName() { return name; }                     // คืนค่าชื่อลูกค้า
    public LocalDate getBirthday() { return birthday; }          // คืนค่าวันเกิด
    public Membership getMembership() { return membership; }     // คืนค่าสมาชิก
    public void setMembership(Membership membership) {
        this.membership = membership;                            // กำหนด/เปลี่ยนข้อมูลสมาชิก
    }

    // ---------- Method ตรวจสอบสถานะ ----------
    public boolean isMemberActive(LocalDate onDate) {
        // true ถ้าเป็นสมาชิกและสมาชิกยังไม่หมดอายุในวันที่กำหนด
        return membership != null && membership.isActive(onDate);
    }

    public boolean isBirthday(LocalDate onDate) {
        // true ถ้าวัน/เดือนตรงกับวันเกิด
        if (birthday == null) return false; // ถ้าไม่กรอกวันเกิดให้ถือว่าไม่ใช่
        return birthday.getMonth() == onDate.getMonth()
                && birthday.getDayOfMonth() == onDate.getDayOfMonth();
    }
}
