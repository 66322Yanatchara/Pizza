package com.example.pizza;

import java.time.format.DateTimeFormatter;

public class ReceiptPrinter {
    // รูปแบบวันที่สำหรับพิมพ์บนใบเสร็จ เช่น 28/09/2025
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** สร้างสตริงใบเสร็จจากออเดอร์ที่กำหนด (พร้อมรูปแบบสวยอ่านง่าย) */
    public static String print(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Pizza POS ===\n");
        sb.append("วันที่: ").append(DF.format(order.getOrderDate())).append("\n");
        sb.append("ช่องทาง: ").append(order.getChannel()).append("\n");
        sb.append("------------------------------------\n");

        // พิมพ์รายการสินค้า: ชื่อ (ตัดให้สั้น), ราคา/ชิ้น, xจำนวน, รวมต่อรายการ
        for (OrderItem it : order.getItems()) {
            String name = it.getProduct().getNameTh();
            double price = it.getProduct().getPrice();
            int qty = it.getQty();
            sb.append(String.format("%-16s %5.2f x%-2d %7.2f\n",
                    shorten(name,16),      // ชื่อสินค้า ตัดเหลือ 16 ตัวอักษร (ลงท้าย … ถ้ายาว)
                    price,                 // ราคา/ชิ้น
                    qty,                   // จำนวน
                    price*qty));           // ยอดรวมต่อรายการ
        }
        sb.append("------------------------------------\n");

        // ยอดย่อยแยกตามหมวด
        double subFood  = order.getSubtotalFood();
        double subDrink = order.getSubtotalDrink();
        double subAll   = order.getSubtotalAll();

        sb.append(String.format("อาหารรวม           %18.2f\n", subFood));
        sb.append(String.format("เครื่องดื่มรวม       %18.2f\n", subDrink));

        // --- แสดงส่วนลดพร้อมคิดเป็นเปอร์เซ็นต์ (เทียบฐานที่เหมาะสม) ---
        if (order.getBirthdayExtraDiscount() > 0) {
            // วันเกิด: คิดเปอร์เซ็นต์เทียบยอดรวมทั้งหมด
            sb.append(String.format("ส่วนลดวันเกิด (%s)  -%17.2f\n",
                    prettyPercent(order.getBirthdayExtraDiscount(), subAll),
                    order.getBirthdayExtraDiscount()));
        } else if (order.getFoodDiscount() > 0) {
            // สมาชิกปกติ: ลดเฉพาะอาหาร → คิดเปอร์เซ็นต์เทียบยอดอาหาร
            sb.append(String.format("ส่วนลดสมาชิกอาหาร (%s) -%14.2f\n",
                    prettyPercent(order.getFoodDiscount(), subFood),
                    order.getFoodDiscount()));
        }

        if (order.getDrinkDiscount() > 0) {
            // ส่วนลดเครื่องดื่ม (ถ้ามีในอนาคต) → เทียบยอดเครื่องดื่ม
            sb.append(String.format("ส่วนลดเครื่องดื่ม (%s) -%14.2f\n",
                    prettyPercent(order.getDrinkDiscount(), subDrink),
                    order.getDrinkDiscount()));
        }

        // ค่าสมัครสมาชิก (ถ้าสมัครในบิลนี้) หรือฟรีกรณีพิเศษ (ปีที่ 4+)
        if (order.getMembershipFee() > 0) {
            sb.append(String.format("ค่าสมัครสมาชิก       %17.2f\n", order.getMembershipFee()));
        } else if (order.isJoinMembershipThisOrder() && order.getMembershipFee() == 0) {
            sb.append("ค่าสมัครสมาชิก       ฟรี (ปีที่ 4+)\n");
        }

        // โปรวันพุธ: ของแถมพิซซ่าฮาวายเอี้ยน 1 ถาด
        if (order.isGotWednesdayPizza()) {
            sb.append("รับฟรี: พิซซ่าฮาวายเอี้ยน 1 ถาด (128.00)\n");
        }

        sb.append("------------------------------------\n");
        // ยอดสุทธิ = (ยอดรวม - ส่วนลดทั้งหมด + ค่าสมัครถ้ามี)
        sb.append(String.format("ยอดสุทธิ             %18.2f\n", order.getGrandTotal()));
        sb.append("ขอบคุณที่ใช้บริการ\n");
        return sb.toString();
    }

    /** ตัดสตริงให้ไม่เกิน len ตัวอักษร ถ้ายาวให้ลงท้ายด้วย '…' */
    private static String shorten(String s, int len) {
        return (s.length() <= len) ? s : s.substring(0, len-1) + "…";
    }

    /** แปลงจำนวนส่วนลดให้เป็นเปอร์เซ็นต์ของฐานที่กำหนด (ปัดให้ดูสวย เช่น 10% หรือ 12.5%) */
    private static String prettyPercent(double discountAmount, double base) {
        if (base <= 0) return "-";                   // กันหารศูนย์
        double pct = discountAmount / base * 100.0;  // คิดเปอร์เซ็นต์

        // ถ้าใกล้จำนวนเต็มมาก ๆ (ต่างน้อยกว่า 0.05) ให้ปัดเป็น % จำนวนเต็ม
        double rounded0 = Math.rint(pct);
        if (Math.abs(pct - rounded0) < 0.05) {
            return String.format("%.0f%%", rounded0);
        }
        // ไม่เช่นนั้น แสดงทศนิยม 1 ตำแหน่ง
        return String.format("%.1f%%", pct);
    }
}
