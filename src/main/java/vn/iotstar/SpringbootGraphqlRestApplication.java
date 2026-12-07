package vn.iotstar;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@SpringBootApplication
public class SpringbootGraphqlRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringbootGraphqlRestApplication.class, args);
    }

    @Bean
    CommandLineRunner seedSampleData(CategoryRepository categoryRepository, ProductRepository productRepository) {
        return args -> {
            if (categoryRepository.count() == 0 && productRepository.count() == 0) {
                Category laptop = categoryRepository.save(new Category(null, "Laptop", "https://placehold.co/120x80?text=Laptop", null));
                Category phone = categoryRepository.save(new Category(null, "Điện thoại", "https://placehold.co/120x80?text=Phone", null));
                Category appliance = categoryRepository.save(new Category(null, "Gia dụng", "https://placehold.co/120x80?text=Home", null));

                productRepository.saveAll(List.of(
                        new Product(null, "Nồi cơm điện Sharp", 25, "Nồi cơm điện 1.8L chống dính", 1250000.0, "https://placehold.co/300x200?text=Noi+Com", appliance),
                        new Product(null, "Máy giặt LG 610", 8, "Máy giặt cửa ngang Inverter 9kg", 8900000.0, "https://placehold.co/300x200?text=LG+610", appliance),
                        new Product(null, "iPhone 13 128GB", 15, "Chip A15 Bionic, màn hình OLED", 13990000.0, "https://placehold.co/300x200?text=iPhone+13", phone),
                        new Product(null, "Samsung Galaxy S24", 12, "Màn hình Dynamic AMOLED 2X", 18500000.0, "https://placehold.co/300x200?text=Galaxy+S24", phone),
                        new Product(null, "Xiaomi Redmi Note 13", 30, "Pin 5000mAh, sạc nhanh 33W", 4590000.0, "https://placehold.co/300x200?text=Redmi+13", phone),
                        new Product(null, "Laptop Asus Vivobook 15", 10, "Core i5, RAM 16GB, SSD 512GB", 14900000.0, "https://placehold.co/300x200?text=Asus+15", laptop),
                        new Product(null, "Laptop Lenovo ThinkPad W540", 6, "Dòng Workstation bền bỉ", 11500000.0, "https://placehold.co/300x200?text=ThinkPad", laptop),
                        new Product(null, "MacBook Air M3 13-inch", 9, "Chip Apple M3, pin 18 giờ", 27990000.0, "https://placehold.co/300x200?text=MacBook+M3", laptop)
                ));
            }
        };
    }
}
