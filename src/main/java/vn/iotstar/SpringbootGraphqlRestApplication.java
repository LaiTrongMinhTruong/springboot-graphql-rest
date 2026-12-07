package vn.iotstar;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import vn.iotstar.entity.Account;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.AccountRepository;
import vn.iotstar.repository.ProductRepository;

@SpringBootApplication
public class SpringbootGraphqlRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringbootGraphqlRestApplication.class, args);
    }

    // Khởi tạo dữ liệu mẫu giống trong slide Mục 05 nếu DB đang trống
    @Bean
    CommandLineRunner seedSampleData(AccountRepository accountRepository, ProductRepository productRepository) {
        return args -> {
            if (accountRepository.count() == 0 && productRepository.count() == 0) {
                Account admin = new Account();
                admin.setFullName("Nguyễn Hữu Trung");
                admin.setEmail("trungnh@hcmute.edu.vn");
                admin.setImages("trung.jpg");
                admin.setAddress("TP. Hồ Chí Minh");
                admin.setPassword("123456");
                admin = accountRepository.save(admin);

                Product p1 = new Product(null, "Laptop IBM W540", "laptop 1", "laptop1.jpg", 10, admin);
                Product p2 = new Product(null, "Laptop Asus 334", "laptop 2", "laptop2.jpg", 20, admin);
                Product p3 = new Product(null, "Iphone 6s", "Phone 1", "phone1.jpg", 10, admin);
                Product p4 = new Product(null, "Samsung s8", "Phone 2", "phone2.jpg", 10, admin);
                Product p5 = new Product(null, "Máy giặt LG 610", "Máy giặt", null, 1, admin);
                productRepository.saveAll(List.of(p1, p2, p3, p4, p5));
            }
        };
    }
}
