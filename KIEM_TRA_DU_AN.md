# Hướng dẫn kiểm tra nhanh dự án `springboot-graphql-rest` (Mục 05 - GraphQL & RESTful API)

Project được xây dựng theo đúng nội dung slide **Mục 05: GraphQL & RestFul API trong Spring Boot** (cổng `7002`, endpoint GraphQL `/apis/graphql`, GraphiQL `/graphiql`, REST API `/api/product` và tự động khởi tạo sẵn dữ liệu mẫu giống trong slide).

---

## 1. Chạy ứng dụng

```bash
cd /home/truong/Documents/workspace-spring-tools-for-eclipse-5.4.0.RELEASE/springboot-graphql-rest
mvn spring-boot:run
```

> MySQL cần đang chạy ở `localhost:3306` (`root` / `123456`). Database `springboot_graphql_db` và dữ liệu mẫu (1 Account + 5 Product) sẽ tự động được tạo khi khởi động lần đầu.

---

## 2. Kiểm tra GraphQL trên GraphiQL

Mở trình duyệt và truy cập:
- **GraphiQL UI:** http://localhost:7002/graphiql?path=/apis/graphql

Dán lần lượt các truy vấn mẫu dưới đây vào khung bên trái rồi nhấn nút **Play (Ctrl+Enter)**:

### A. Lấy danh sách Product (Slide trang 14)
```graphql
query {
  products {
    id
    title
    description
    images
    amount
  }
}
```

### B. Lấy Product theo ID kèm thông tin Account liên kết (Slide trang 15)
```graphql
query {
  productById(id: "1") {
    amount
    description
    images
    title
    account {
      fullName
      email
      images
    }
  }
}
```

### C. Tạo Product mới bằng Mutation (Slide trang 16)
```graphql
mutation {
  createProduct(
    product: {
      title: "Laptop 6"
      accountId: "1"
      amount: 10
      description: "Test"
      images: "trung.jpg"
    }
  ) {
    id
    title
    description
    images
    amount
  }
}
```

### D. Các Query & Mutation bổ sung cho Account / Product
```graphql
# Lấy danh sách Account kèm các Product của Account đó
query {
  accounts {
    id
    fullName
    email
    address
    products {
      id
      title
    }
  }
}

# Tìm Account theo tên
query {
  accountsByFullName(fullName: "Trung") {
    id
    fullName
    email
  }
}

# Tạo Account mới
mutation {
  createAccount(
    account: {
      email: "sv01@hcmute.edu.vn"
      fullName: "Nguyễn Văn A"
      address: "TP.HCM"
      images: "avatar.jpg"
      password: "123"
    }
  ) {
    id
    email
    fullName
  }
}
```

---

## 3. Kiểm tra RESTful API (Slide trang 13–15)

Mở trên trình duyệt hoặc chạy `curl`:
- Danh sách sản phẩm: http://localhost:7002/api/product
- Chi tiết sản phẩm 1: http://localhost:7002/api/product/1

```bash
# Lấy tất cả Product
curl -s http://localhost:7002/api/product | jq .

# Lấy Product theo ID
curl -s http://localhost:7002/api/product/1 | jq .

# Thêm Product bằng REST
curl -s -X POST http://localhost:7002/api/product \
  -H "Content-Type: application/json" \
  -d '{"title":"Bàn phím cơ","description":"Switch đỏ","images":"kb.jpg","amount":5}' | jq .
```

---

## 4. Chạy bộ test tự động

```bash
cd /home/truong/Documents/workspace-spring-tools-for-eclipse-5.4.0.RELEASE/springboot-graphql-rest
mvn clean test
```
