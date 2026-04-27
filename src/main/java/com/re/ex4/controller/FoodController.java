package com.re.ex4.controller;

import com.re.ex4.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/food")
public class FoodController {
    private static List<Food> foodList = new ArrayList<>();
    private static final String UPLOAD_PATH = "C:/RikkeiFood_Temp/";

    @GetMapping("/list")
    public String showList(Model model) {
        model.addAttribute("foods", foodList);
        return "food-list";
    }

    @PostMapping("/add")
    public String handleAddFood( @RequestParam("name") String name, @RequestParam("category") String category, @RequestParam("price") double price, @RequestParam("image") MultipartFile file, Model model) {

        if (price < 0) {
            model.addAttribute("error", "Giá tiền không được âm!");
            return "add-food-form";
        }

        if (file.isEmpty()) {
            model.addAttribute("error", "Vui lòng đính kèm ảnh món ăn!");
            return "add-food-form";
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            model.addAttribute("error", "Chỉ chấp nhận định dạng ảnh (jpg, png, jpeg)!");
            return "add-food-form";
        }

        try {
            File uploadDir = new File(UPLOAD_PATH);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File destination = new File(UPLOAD_PATH + fileName);
            file.transferTo(destination);

            Food newFood = new Food(UUID.randomUUID().toString(), name, category, price, fileName);
            foodList.add(newFood);

            System.out.println("=== THÊM MÓN ĂN THÀNH CÔNG ===");
            System.out.println("Tên món: " + newFood.getName());
            System.out.println("Giá: " + newFood.getPrice());
            System.out.println("Đường dẫn ảnh: " + destination.getAbsolutePath());
            System.out.println("Tổng số món hiện tại: " + foodList.size());

            return "redirect:success";

        } catch (IOException e) {
            model.addAttribute("error", "Lỗi khi lưu file: " + e.getMessage());
            return "add-food-form";
        }
    }
}
