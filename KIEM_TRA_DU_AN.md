# Hướng dẫn kiểm tra dự án `springboot-graphql-rest` (Mục 05 — GraphQL + AJAX + Thymeleaf)

Project đáp ứng đầy đủ 3 yêu cầu của **Mục 5**:
1. Hiển thị tất cả **Product có giá (`price`) từ thấp đến cao** trong trang **Home** (GraphQL + AJAX trên Thymeleaf).
2. Lấy tất cả **Product của 01 Category** hiển thị trong trang **Home** (GraphQL + AJAX trên Thymeleaf).
3. **CRUD, tìm kiếm có phân trang** trên cả 2 bảng **Product** và **Category** bằng GraphQL + AJAX trên Thymeleaf.

---

## 1. Khởi chạy ứng dụng

```bash
cd /home/truong/Documents/workspace-spring-tools-for-eclipse-5.4.0.RELEASE/springboot-graphql-rest
mvn spring-boot:run
```

> MySQL chạy ở `localhost:3306` (`root` / `123456`). Database `springboot_graphql_m5_db` và dữ liệu mẫu (3 Category + 8 Product với nhiều mức giá) sẽ tự động được tạo khi chạy lần đầu.

---

## 2. Danh sách trang cần kiểm tra

| Chức năng | Đường dẫn | Nội dung kiểm tra |
|---|---|---|
| **Trang Home (GraphQL + AJAX)** | http://localhost:7002/ | Hiển thị tất cả sản phẩm sắp xếp **giá từ thấp → cao**; bấm từng nút Category để lọc tất cả sản phẩm thuộc 01 Category |
| **CRUD + Tìm kiếm + Phân trang Category** | http://localhost:7002/admin/categories | Tìm theo tên, đổi số dòng/trang, chuyển trang, Thêm / Sửa / Xóa Category qua GraphQL |
| **CRUD + Tìm kiếm + Phân trang Product** | http://localhost:7002/admin/products | Tìm theo tên, đổi số dòng/trang, chuyển trang, Thêm / Sửa / Xóa Product (chọn Category) qua GraphQL |
| **GraphiQL Explorer** | http://localhost:7002/graphiql?path=/apis/graphql | Test trực tiếp các Query / Mutation GraphQL |

---

## 3. Câu truy vấn mẫu để test trên GraphiQL

```graphql
# 1. Tất cả product giá từ thấp đến cao
query {
  productsByPriceAsc {
    id
    title
    price
    quantity
    category { id name }
  }
}

# 2. Tất cả product của 01 category (vd: categoryId = 1)
query {
  productsByCategory(categoryId: "1") {
    id
    title
    price
    category { name }
  }
}

# 3. Tìm kiếm có phân trang bảng Product
query {
  products(keyword: "Laptop", page: 0, size: 5) {
    content { id title price }
    totalElements
    totalPages
    number
  }
}

# 4. Tìm kiếm có phân trang bảng Category
query {
  categories(keyword: "", page: 0, size: 5) {
    content { id name images }
    totalElements
    totalPages
    number
  }
}
```

---

## 4. Chạy bộ test tự động

```bash
cd /home/truong/Documents/workspace-spring-tools-for-eclipse-5.4.0.RELEASE/springboot-graphql-rest
mvn clean test
```
