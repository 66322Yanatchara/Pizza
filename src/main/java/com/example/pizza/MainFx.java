package com.example.pizza;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.util.*;

/**
 * MainFx: หน้าขาย Pizza แบบ POS
 * - ซ้าย: ข้อมูลลูกค้า + สมาชิก (เดิม)
 * - กลาง: เมนูเป็น "การ์ดกริด" แต่ละการ์ดมีปุ่ม +/-
 * - ขวา: ใบเสร็จ + ปุ่มคำนวณ/บันทึก PDF
 */
public class MainFx extends Application {

    @Override
    public void start(Stage stage) {
        Menu menu = new Menu(); // แหล่งข้อมูลเมนู

        // ====== Header ======
        Label title = new Label("Pizza POS (JavaFX Demo)");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        HBox header = new HBox(title);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(10));

        // ====== ฟอร์มข้อมูลลูกค้า ======
        TextField name = new TextField();
        DatePicker birthday = new DatePicker();
        DatePicker orderDate = new DatePicker(LocalDate.now());
        ToggleGroup channel = new ToggleGroup();
        RadioButton dine = new RadioButton("ทานที่ร้าน");
        dine.setToggleGroup(channel); dine.setSelected(true);
        RadioButton take = new RadioButton("ซื้อกลับบ้าน");
        take.setToggleGroup(channel);

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        form.addRow(0, new Label("ชื่อลูกค้า:"), name);
        form.addRow(1, new Label("วันเกิด:"), birthday);
        form.addRow(2, new Label("วันที่สั่ง:"), orderDate);
        form.add(new Label("ช่องทาง:"), 0, 3);
        form.add(new HBox(12, dine, take), 1, 3);

        TitledPane customerPane = new TitledPane("ข้อมูลลูกค้า", form);
        customerPane.setExpanded(true);

        // ====== ฟอร์มสมาชิก ======
        CheckBox hasMember = new CheckBox("เป็นสมาชิกอยู่แล้ว");
        DatePicker startDate = new DatePicker();
        Spinner<Integer> years = new Spinner<>(0, 20, 0);
        CheckBox joinNow = new CheckBox("สมัคร/ต่ออายุในบิลนี้");

        GridPane mp = new GridPane();
        mp.setHgap(10); mp.setVgap(10);
        mp.add(hasMember, 0, 0, 2, 1);
        mp.addRow(1, new Label("เริ่มรอบ:"), startDate);
        mp.addRow(2, new Label("ต่อเนื่อง (ปี):"), years);
        mp.add(joinNow, 0, 3, 2, 1);

        TitledPane memberPane = new TitledPane("ข้อมูลสมาชิก", mp);
        memberPane.setExpanded(false);

        VBox left = new VBox(12, customerPane, memberPane);
        left.setPrefWidth(380);
        left.setPadding(new Insets(10));

        // ====== ใบเสร็จ (ขวา) ======
        TextArea receiptArea = new TextArea();
        receiptArea.setPrefRowCount(22);
        Button calcBtn = new Button("คำนวณ/พิมพ์ใบเสร็จ");
        Button savePdfBtn = new Button("บันทึก PDF & ปิดบิล");

        VBox right = new VBox(10,
                new Label("ใบเสร็จ"),
                new HBox(10, calcBtn, savePdfBtn),
                receiptArea
        );
        right.setPrefWidth(420);
        right.setPadding(new Insets(10));

        // ====== สถานะออเดอร์ชั่วคราว (ตะกร้า) ======
        final Order[] orderBox = { new Order(LocalDate.now(), Order.Channel.DINE_IN, new Customer("", null)) };

        // ====== กริดเมนู (กลาง) ======
        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12);
        grid.setPadding(new Insets(10));
        int COLS = 3; // จำนวนคอลัมน์ของการ์ด

        // เก็บ label ตัวเลขจำนวนบนการ์ดแต่ละอัน เพื่ออัปเดตได้ง่าย
        Map<String, Label> qtyBadges = new HashMap<>(); // key = productCode

        // helper: อ่านจำนวนของสินค้า p ในตะกร้า
        java.util.function.Function<String, Integer> getQtyInCart = code -> {
            return orderBox[0].getItems().stream()
                    .filter(it -> it.getProduct().getCode().equals(code))
                    .mapToInt(OrderItem::getQty).sum();
        };

        // helper: อัปเดต badge ทุกการ์ดให้ตรงกับตะกร้า
        Runnable refreshBadges = () -> {
            qtyBadges.forEach((code, lab) -> lab.setText(String.valueOf(getQtyInCart.apply(code))));
        };

        // สร้างการ์ดเมนูทีละตัว
        // แก้: menu.all() คืน Collection -> ใช้ for-each แล้วนับ i เอง
        Collection<Product> all = menu.all();
        int i = 0;
        for (Product p : all) {
            // ชื่อ+ราคา (สองบรรทัด)
            Label nameLbl = new Label(p.getCode() + " - " + p.getNameTh());
            nameLbl.setStyle("-fx-font-weight: bold;");
            Label priceLbl = new Label(String.format("฿%.2f", p.getPrice()));

            // ปุ่ม +/- และป้ายจำนวน (badge)
            Button plus = new Button("+");
            Button minus = new Button("–");
            Label badge = new Label("0"); // จำนวนในตะกร้าของสินค้านี้
            badge.setMinWidth(28);
            badge.setAlignment(Pos.CENTER);
            badge.setStyle("-fx-background-color: #e9eef6; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

            qtyBadges.put(p.getCode(), badge);

            // กรอบควบคุมจำนวน
            HBox controls = new HBox(8, minus, badge, plus);
            controls.setAlignment(Pos.CENTER_RIGHT);

            // การ์ดของสินค้า
            VBox card = new VBox(6, nameLbl, priceLbl, controls);
            card.setPadding(new Insets(12));
            card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-border-color: #dfe3e8;
                    -fx-border-radius: 12;
                    -fx-background-radius: 12;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.04), 10, 0, 0, 2);
                    """);
            card.setPrefSize(220, 100);

            // ---- Action: เพิ่ม 1 ชิ้น ----
            plus.setOnAction(e -> {
                orderBox[0].add(p, 1);
                receiptArea.appendText("เพิ่ม: " + p.getNameTh() + " x1\n");
                refreshBadges.run();
            });

            // ---- Action: ลบ 1 ชิ้น (ถ้ามี) ----
            minus.setOnAction(e -> {
                // สร้างออเดอร์ใหม่จากหัวบิลเดิม แล้วคัดลอก items โดยลดตัวนี้ลง 1
                Order newOrder = new Order(orderBox[0].getOrderDate(), orderBox[0].getChannel(), orderBox[0].getCustomer());
                orderBox[0].getItems().forEach(it -> {
                    int keep = it.getQty();
                    if (it.getProduct().getCode().equals(p.getCode())) keep = Math.max(0, keep - 1);
                    if (keep > 0) newOrder.add(it.getProduct(), keep);
                });
                orderBox[0] = newOrder;
                receiptArea.appendText("ลบ: " + p.getNameTh() + " x1\n");
                refreshBadges.run();
            });

            // วางลงกริด (ใช้ตัวนับ i สำหรับตำแหน่ง)
            int r = i / COLS, c = i % COLS;
            grid.add(card, c, r);
            i++;
        }

        // ใส่หัว "เมนู" และให้ grid ขยายได้
        VBox center = new VBox(8, new Label("เมนู"), grid);
        VBox.setVgrow(grid, Priority.ALWAYS);
        center.setPrefWidth(520);
        center.setPadding(new Insets(10));

        // ====== Layout หลัก ======
        HBox content = new HBox(16, left, center, right);
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(content);

        Scene scene = new Scene(root, 1250, 720);
        stage.setTitle("Pizza POS (JavaFX Demo)");
        stage.setScene(scene);
        stage.show();

        // ====== รีเซ็ตทั้งฟอร์ม/ตะกร้า หลังปิดบิล ======
        Runnable resetBill = () -> {
            orderDate.setValue(LocalDate.now());
            dine.setSelected(true);
            name.clear(); birthday.setValue(null);
            hasMember.setSelected(false); startDate.setValue(null);
            years.getValueFactory().setValue(0); joinNow.setSelected(false);
            receiptArea.clear();
            orderBox[0] = new Order(LocalDate.now(), Order.Channel.DINE_IN, new Customer("", null));
            refreshBadges.run();
        };

        // ====== คำนวณ/พิมพ์ใบเสร็จ ======
        calcBtn.setOnAction(e -> {
            // สร้างออเดอร์จริงจากค่าฟอร์มปัจจุบัน
            LocalDate od = orderDate.getValue();
            Order.Channel ch = dine.isSelected() ? Order.Channel.DINE_IN : Order.Channel.TAKE_OUT;
            Customer c = new Customer(name.getText(), birthday.getValue());
            Order order = new Order(od, ch, c);

            // คัดลอกรายการจากตะกร้า
            orderBox[0].getItems().forEach(it -> order.add(it.getProduct(), it.getQty()));

            // สมาชิก
            if (hasMember.isSelected() && startDate.getValue() != null) {
                c.setMembership(new Membership(startDate.getValue(), years.getValue()));
            }
            order.setJoinMembershipThisOrder(joinNow.isSelected());
            if (joinNow.isSelected()) {
                Membership cur = c.getMembership();
                int nextYears = (cur == null ? 0 : cur.getConsecutiveYears() + 1);
                LocalDate newStart = (cur != null && cur.isActive(od))
                        ? cur.getExpiryDate().plusDays(1)
                        : od;
                c.setMembership(new Membership(newStart, nextYears));
            }

            // โปรโมชั่น + แสดงใบเสร็จ
            PromotionEngine engine = new PromotionEngine();
            engine.applyAll(order);
            receiptArea.setText(ReceiptPrinter.print(order));

            // เก็บไว้เป็นสถานะล่าสุด (ใช้กดบันทึก PDF)
            orderBox[0] = order;
            refreshBadges.run(); // จำนวนบนการ์ดจะสะท้อนตาม order ล่าสุด
        });

        // ====== บันทึก PDF & ปิดบิล ======
        savePdfBtn.setOnAction(e -> {
            String txt = receiptArea.getText();
            if (txt == null || txt.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "กรุณากด \"คำนวณ/พิมพ์ใบเสร็จ\" ก่อนบันทึก PDF").showAndWait();
                return;
            }
            FileChooser fc = new FileChooser();
            fc.setTitle("บันทึกใบเสร็จเป็น PDF");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            fc.setInitialFileName("receipt-" + java.time.LocalDateTime.now().toString().replace(':','-').substring(0,16) + ".pdf");
            File file = fc.showSaveDialog(stage);
            if (file == null) return;

            try {
                ReceiptPdfExporter.saveReceiptText(txt, file);
                new Alert(Alert.AlertType.INFORMATION, "บันทึก PDF เรียบร้อย:\n" + file.getAbsolutePath()).showAndWait();
                resetBill.run(); // เริ่มบิลใหม่
            } catch (Exception ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "บันทึก PDF ไม่สำเร็จ:\n" + ex.getMessage()).showAndWait();
            }
        });
    }

    public static void main(String[] args) { launch(args); }
}
