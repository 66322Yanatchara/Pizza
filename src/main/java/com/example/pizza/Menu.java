package com.example.pizza;

import java.util.*;

public class Menu {
    private final Map<String, Product> map = new LinkedHashMap<>();

    public Menu() {
        // --- Pizza --- (ตัวอย่างชื่อและราคา)
        add(new Product("PZ01", "พิซซ่าฮาวายเอียน", 299, Product.Category.PIZZA));
        add(new Product("PZ02", "พิซซ่าซีฟู้ด", 399, Product.Category.PIZZA));
        add(new Product("PZ03", "พิซซ่าเรดฮาวายเอียน", 128, Product.Category.PIZZA)); // สำหรับโปรวันพุธ

        // --- Sides ---
        add(new Product("SD01", "ไก่ทอดเกาหลี", 129, Product.Category.SIDE));
        add(new Product("SD02", "ไก่บาร์บีคิว", 129, Product.Category.SIDE));
        add(new Product("SD03", "ซีซาร์สลัด", 89, Product.Category.SIDE));
        add(new Product("SD04", "เฟรนช์ฟรายส์", 69, Product.Category.SIDE));
        add(new Product("SD05", "ชิคเก้นสติก", 79, Product.Category.SIDE));
        add(new Product("SD06", "คริสปี้หอมทอด", 79, Product.Category.SIDE));

        // --- Drinks ---
        add(new Product("DR01", "โค้ก 1.25 ลิตร", 45, Product.Category.DRINK));
        add(new Product("DR02", "โค้กไม่มีน้ำตาล", 45, Product.Category.DRINK));
        add(new Product("DR03", "สไปร์ท", 45, Product.Category.DRINK));
    }

    private void add(Product p) { map.put(p.getCode(), p); }
    public Product get(String code) { return map.get(code); }
    public Collection<Product> all() { return map.values(); }
}
