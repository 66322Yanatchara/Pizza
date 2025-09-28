package com.example.pizza;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.junit.jupiter.api.Assertions.*;

public class PromotionEngineTest {

    // เมนูตัวอย่างที่ใช้ในเทส (ต้องมี PZ01, PZ02, DR01 ตามที่ทดสอบ)
    private final Menu menu = new Menu();
    // เครื่องคำนวณโปรโมชั่นที่จะทดสอบ
    private final PromotionEngine pe = new PromotionEngine();

    // ============ ส่วนลดสมาชิก ============

    @Test
    void nonMember_noDiscount_evenOnBirthday() {
        LocalDate today = LocalDate.now();
        // เคส: ไม่เป็นสมาชิก แต่วันเกิดตรงกับวันนี้ → ห้ามได้ส่วนลดใด ๆ
        Customer c = new Customer("NonMember", today);
        Order o = new Order(today, Order.Channel.TAKE_OUT, c);
        o.add(menu.get("PZ01"), 2); // อาหาร
        o.add(menu.get("DR01"), 1); // เครื่องดื่ม

        pe.applyAll(o);

        assertEquals(0.0, o.getFoodDiscount(), 0.001, "non-member should not get 10% food");
        assertEquals(0.0, o.getBirthdayExtraDiscount(), 0.001, "non-member should not get 15% birthday");
        assertEquals(0.0, o.getDrinkDiscount(), 0.001, "no drink discount for non-member");
    }

    @Test
    void member_gets10PercentOnFood_only() {
        LocalDate today = LocalDate.now();
        // เคส: เป็นสมาชิก (ยัง active) แต่ไม่ใช่วันเกิด → ได้ลด 10% เฉพาะอาหาร
        Customer c = new Customer("Member", LocalDate.of(2000,1,1));
        c.setMembership(new Membership(today.minusMonths(2), 1)); // ยังไม่หมดอายุ

        Order o = new Order(today, Order.Channel.TAKE_OUT, c);
        o.add(menu.get("PZ01"), 2); // 299*2
        o.add(menu.get("DR01"), 2); // 45*2

        pe.applyAll(o);

        assertEquals(299*2 * 0.10, o.getFoodDiscount(), 0.01, "member gets 10% on food");
        assertEquals(0.0, o.getBirthdayExtraDiscount(), 0.001, "not birthday");
        assertEquals(0.0, o.getDrinkDiscount(), 0.001, "drink not discounted in this rule");
    }

    @Test
    void member_onBirthday_gets15PercentOnAll() {
        LocalDate today = LocalDate.now();
        // เคส: เป็นสมาชิกและเป็น "วันเกิดวันนี้" → ได้ 15% ทั้งบิล (แทน 10% อาหาร)
        Customer c = new Customer("BirthdayMember", today);
        c.setMembership(new Membership(today.minusMonths(3), 2)); // active

        Order o = new Order(today, Order.Channel.DINE_IN, c);
        o.add(menu.get("PZ01"), 1);
        o.add(menu.get("DR01"), 1);

        pe.applyAll(o);

        double subtotalAll = o.getSubtotalAll();
        assertEquals(subtotalAll * 0.15, o.getBirthdayExtraDiscount(), 0.01, "15% of all on birthday");
        assertEquals(0.0, o.getFoodDiscount(), 0.01, "birthday 15% replaces 10% food");
    }

    @Test
    void expiredMember_noDiscount() {
        LocalDate today = LocalDate.now();
        // เคส: สมาชิกหมดอายุ → ห้ามได้ส่วนลด
        Customer c = new Customer("Expired", LocalDate.of(2000,2,2));
        c.setMembership(new Membership(today.minusYears(2), 1)); // เริ่มมาเกิน 1 ปี → หมดอายุ

        Order o = new Order(today, Order.Channel.TAKE_OUT, c);
        o.add(menu.get("PZ01"), 1);

        pe.applyAll(o);

        assertEquals(0.0, o.getFoodDiscount(), 0.001);
        assertEquals(0.0, o.getBirthdayExtraDiscount(), 0.001);
    }

    // ============ โปรวันพุธ ============

    @Test
    void wednesdayPromo_dineIn_totalBeforeDiscount_ge_1000_getsFreePizza() {
        // หา "วันพุธถัดไปหรือวันพุธของสัปดาห์นี้" เพื่อให้เทสไม่ผูกกับปฏิทินจริง
        LocalDate wed = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.WEDNESDAY));
        Customer c = new Customer("Any", LocalDate.of(2000,3,3)); // เป็น/ไม่เป็นสมาชิกก็ได้
        Order o = new Order(wed, Order.Channel.DINE_IN, c);

        // ยอดก่อนลด >= 1000 → ต้องได้พิซซ่าฟรี
        o.add(menu.get("PZ02"), 2); // 399*2 = 798
        o.add(menu.get("PZ01"), 1); // +299 = 1097

        pe.applyAll(o);
        assertTrue(o.isGotWednesdayPizza(), "Should get free pizza when >=1000 on Wednesday dine-in");
    }

    @Test
    void wednesdayPromo_takeOut_noGift() {
        LocalDate wed = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.WEDNESDAY));
        Customer c = new Customer("Any", LocalDate.of(2000,3,3));
        Order o = new Order(wed, Order.Channel.TAKE_OUT, c);

        o.add(menu.get("PZ02"), 3); // ถึงยอด แต่เป็น take-out → ไม่ได้ของแถม

        pe.applyAll(o);
        assertFalse(o.isGotWednesdayPizza(), "Take-out should not receive Wednesday dine-in gift");
    }

    @Test
    void wednesdayPromo_dineIn_underThreshold_noGift() {
        LocalDate wed = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.WEDNESDAY));
        Customer c = new Customer("Any", LocalDate.of(2000,3,3));
        Order o = new Order(wed, Order.Channel.DINE_IN, c);

        // ยอดก่อนลด 299 + 45 = 344 < 1000 → ไม่เข้าเงื่อนไข
        o.add(menu.get("PZ01"), 1);
        o.add(menu.get("DR01"), 1);

        pe.applyAll(o);
        assertFalse(o.isGotWednesdayPizza(), "Below 1000 should not receive gift");
    }

    // ============ ค่าสมัครสมาชิก (เงื่อนไข ≥ 4 ปี ฟรี) ============

    @Test
    void membership_joinFee_isFree_when_consecutiveYears_ge_4() {
        LocalDate today = LocalDate.now();
        // เทสค่าธรรมเนียมแรกเข้า: ปีที่ 4 ขึ้นไป = ฟรี, ต่ำกว่า = 100 บาท
        assertEquals(0.0,   new Membership(today, 4).getJoinFeeBaht(), 0.001, "4 years => free");
        assertEquals(0.0,   new Membership(today, 7).getJoinFeeBaht(), 0.001, "7 years => free");
        assertEquals(100.0, new Membership(today, 3).getJoinFeeBaht(), 0.001, "3 years => 100");
        assertEquals(100.0, new Membership(today, 0).getJoinFeeBaht(), 0.001, "first year => 100");
    }
}
