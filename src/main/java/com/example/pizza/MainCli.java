package com.example.pizza;

import java.time.LocalDate;
import java.util.Scanner;

public class MainCli {
    public static void main(String[] args) {
        Menu menu = new Menu();
        Scanner sc = new Scanner(System.in);

        System.out.println("=== สั่งพิซซ่า (Console) ===");
        System.out.print("ชื่อลูกค้า: ");
        String name = sc.nextLine().trim();
        System.out.print("วันเกิด (yyyy-MM-dd) เช่น 2004-09-20: ");
        String b = sc.nextLine().trim();
        LocalDate birthday = b.isEmpty() ? null : LocalDate.parse(b);
        Customer customer = new Customer(name, birthday);

        System.out.print("วันนี้ (yyyy-MM-dd) [Enter=today]: ");
        String d = sc.nextLine().trim();
        LocalDate today = d.isEmpty() ? LocalDate.now() : LocalDate.parse(d);

        System.out.print("ช่องทาง (1=ทานที่ร้าน, 2=ซื้อกลับบ้าน): ");
        int ch = Integer.parseInt(sc.nextLine().trim());
        Order.Channel channel = (ch == 1) ? Order.Channel.DINE_IN : Order.Channel.TAKE_OUT;
        Order order = new Order(today, channel, customer);

        System.out.println("-- เมนู --");
        menu.all().forEach(p -> System.out.println(p.getCode() + " : " + p));
        while (true) {
            System.out.print("ใส่รหัสสินค้า (หรือ Enter เพื่อจบ): ");
            String code = sc.nextLine().trim();
            if (code.isEmpty()) break;
            Product p = menu.get(code);
            if (p == null) {
                System.out.println("ไม่พบสินค้า");
                continue;
            }
            System.out.print("จำนวน: ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            order.add(p, qty);
        }

        // ----- ข้อมูลสมาชิก -----
        System.out.print("เป็นสมาชิกอยู่แล้วหรือไม่? (y/n): ");
        boolean hasMember = sc.nextLine().trim().equalsIgnoreCase("y");
        if (hasMember) {
            System.out.print("วันที่เริ่มรอบปัจจุบัน (yyyy-MM-dd): ");
            LocalDate start = LocalDate.parse(sc.nextLine().trim());
            System.out.print("สมัครต่อเนื่องมากี่ปี (ก่อนรอบนี้)?: ");
            int years = Integer.parseInt(sc.nextLine().trim());
            Membership m = new Membership(start, years);
            customer.setMembership(m);

            // แสดงวันหมดอายุและสถานะวันนี้
            LocalDate exp = m.getExpiryDate();
            boolean active = m.isActive(today);
            System.out.println("วันหมดอายุ: " + exp + " | สถานะ: " + (active ? "ใช้สิทธิ์ได้" : "หมดอายุ"));
        }

        System.out.print("ต้องการสมัคร/ต่ออายุสมาชิกในบิลนี้หรือไม่? (y/n): ");
        boolean joinNow = sc.nextLine().trim().equalsIgnoreCase("y");
        order.setJoinMembershipThisOrder(joinNow);
        if (joinNow) {
            Membership cur = customer.getMembership();
            int nextYears = (cur == null ? 0 : cur.getConsecutiveYears() + 1);

            // ถ้ามีสมาชิกเดิมและยัง Active → ต่ออายุจากวันถัดจากวันหมดอายุ
            LocalDate newStart;
            if (cur != null && cur.isActive(today)) {
                newStart = cur.getExpiryDate().plusDays(1);
            } else {
                newStart = today;
            }

            Membership newM = new Membership(newStart, nextYears);
            customer.setMembership(newM);

            System.out.printf("ค่าสมัครรอบนี้: %.2f บาท%n", newM.getJoinFeeBaht());
            System.out.println("วันหมดอายุใหม่: " + newM.getExpiryDate());
        }

        // ----- คำนวณโปรโมชั่นและใบเสร็จ -----
        PromotionEngine engine = new PromotionEngine();
        engine.applyAll(order);

        String receipt = ReceiptPrinter.print(order);
        System.out.println(receipt);
    }
}
