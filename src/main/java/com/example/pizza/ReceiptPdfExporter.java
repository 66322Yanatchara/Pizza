package com.example.pizza;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class ReceiptPdfExporter {

    // ความยาวตัวอักษรต่อบรรทัดแบบง่าย (ไม่อิงความกว้างจริงของฟอนต์)
    private static final int LINE_WIDTH = 80;

    /** สร้าง/บันทึก "ข้อความใบเสร็จ" เป็นไฟล์ PDF ขนาด A5 แนวตั้ง (รองรับภาษาไทย) */
    public static void saveReceiptText(String receiptText, File outFile) throws IOException {
        // ใช้ try-with-resources ให้ปิดเอกสารอัตโนมัติ
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A5); // หน้ากระดาษ A5
            doc.addPage(page);

            // 1) โหลดฟอนต์ไทย (ฝังลง PDF เพื่อให้เปิดได้ทุกเครื่อง)
            PDType0Font font = loadThaiFont(doc);

            // ตั้งค่าระยะขอบและพารามิเตอร์การพิมพ์
            float margin = 36;                          // ระยะขอบซ้าย/บน (พอยท์)
            float y = page.getMediaBox().getHeight() - margin; // จุดเริ่มต้นจากมุมซ้ายบน
            float leading = 14;                         // ระยะบรรทัด (บวกเป็นลงบรรทัดใหม่)
            float fontSize = 11;                        // ขนาดตัวอักษร

            // สร้าง content stream เพื่อ "เขียน" ลงหน้า
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(font, fontSize);
                cs.newLineAtOffset(margin, y); // ย้ายปากกามาที่ตำแหน่งเริ่มต้น

                // 2) เขียนทีละบรรทัด โดยตัดข้อความยาวให้พอดีความกว้างแบบง่าย ๆ
                List<String> lines = receiptText.lines().toList();
                for (String line : lines) {
                    for (String chunk : wrap(line)) { // หั่นบรรทัดยาวเป็นบล็อกเล็ก ๆ
                        cs.showText(chunk);           // พิมพ์บล็อกข้อความ
                        cs.newLineAtOffset(0, -leading); // ขึ้นบรรทัดใหม่ (เลื่อนลง)
                    }
                }
                cs.endText();
            }

            // บันทึกไฟล์ออกปลายทาง
            doc.save(outFile);
        }
    }

    /** โหลดฟอนต์ไทยจาก classpath: /fonts/NotoSansThai-Regular.ttf (ถ้าไม่เจอ ลองดึงจาก Windows Fonts) */
    private static PDType0Font loadThaiFont(PDDocument doc) throws IOException {
        // พยายามโหลดจาก resources (เหมาะกับโปรเจ็กต์ที่บันเดิลฟอนต์มาเอง)
        try (InputStream in = ReceiptPdfExporter.class.getResourceAsStream("/fonts/NotoSansThai-Regular.ttf")) {
            if (in != null) return PDType0Font.load(doc, in, true); // embed = true
        }
        // แผนสำรอง: หยิบฟอนต์จากระบบ Windows (แก้ path ให้ตรงกับเครื่องที่ใช้งาน)
        File winFont1 = new File("C:\\Windows\\Fonts\\THSarabunNew.ttf");
        if (winFont1.exists()) return PDType0Font.load(doc, winFont1);

        File winFont2 = new File("C:\\Windows\\Fonts\\Tahoma.ttf");
        if (winFont2.exists()) return PDType0Font.load(doc, winFont2);

        // ถ้ายังไม่พบ ให้แจ้งผู้ใช้ให้วางฟอนต์ใน resources
        throw new IOException("ไม่พบฟอนต์ไทย: ใส่ NotoSansThai-Regular.ttf ไว้ที่ src/main/resources/fonts/");
    }

    /** ตัดบรรทัดแบบง่าย: นับจำนวนตัวอักษรตาม LINE_WIDTH (ไม่แม่นเรื่องความกว้างฟอนต์) */
    private static List<String> wrap(String s) {
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        if (s == null) { out.add(""); return out; }
        int i = 0;
        while (i < s.length()) {
            int end = Math.min(i + LINE_WIDTH, s.length()); // ตัดตำแหน่งสิ้นสุดบล็อก
            out.add(s.substring(i, end));                   // เก็บบล็อกข้อความ
            i = end;                                        // เลื่อนไปยังตำแหน่งถัดไป
        }
        if (out.isEmpty()) out.add(""); // กันกรณีเป็นสตริงว่าง
        return out;
    }
}
