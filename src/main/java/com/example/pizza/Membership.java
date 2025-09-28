package com.example.pizza;

import java.time.LocalDate;

public class Membership {
    private final LocalDate startDate; // วันที่สมัครรอบปัจจุบัน
    private final int consecutiveYears; // จำนวนปีที่สมัครต่อเนื่องก่อนหน้ารอบนี้ (ถ้าสมัครปีแรก = 0)

    public Membership(LocalDate startDate, int consecutiveYears) {
        this.startDate = startDate;
        this.consecutiveYears = Math.max(0, consecutiveYears);
    }

    public LocalDate getStartDate() { return startDate; }
    public int getConsecutiveYears() { return consecutiveYears; }

    public LocalDate getExpiryDate() {
        // อายุสมาชิก 1 ปี นับจากวันสมัคร เช่น 20 ก.ย. 68 -> หมดอายุ 19 ก.ย. 69
        return startDate.plusYears(1).minusDays(1);
    }

    public boolean isActive(LocalDate onDate) {
        return !onDate.isAfter(getExpiryDate());
    }

    /** ค่าสมัครปัจจุบัน: ถ้าสมัครต่อเนื่องครบ 4 ปีขึ้นไป = ฟรี */
    public double getJoinFeeBaht() {
        return (consecutiveYears >= 4) ? 0.0 : 100.0;
    }
}
