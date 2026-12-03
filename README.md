# Huy Thiện — cửa hàng công nghệ

Đồ án môn Hệ phân tán: web app bán hàng công nghệ với giao diện tự thiết kế, frontend HTML/CSS/JavaScript và backend Java Spring Boot REST.

## Chạy ứng dụng

Cần cài **JDK 17+** và **Maven 3.8+**. Từ thư mục dự án, chạy:

```powershell
mvn spring-boot:run
```

Mở `http://localhost:8080`. Spring Boot phục vụ giao diện và API cùng một địa chỉ.

## API mẫu

- `GET /api/health` — trạng thái dịch vụ.
- `GET /api/products` — danh sách sản phẩm demo.
- `POST /api/orders` — tạo đơn hàng; cần `customerName`, `phone`, `address` và `items` (mỗi dòng gồm `productId`, `quantity`).

Ví dụ body đặt hàng:

```json
{
  "customerName": "Nguyễn Văn A",
  "phone": "0901234567",
  "address": "Quận 1, TP. Hồ Chí Minh",
  "items": [{ "productId": 1, "quantity": 1 }]
}
```

Đơn hàng hiện được lưu trong bộ nhớ để minh họa luồng REST; dữ liệu sẽ mất khi khởi động lại server. Giỏ hàng demo được lưu trong `localStorage` của trình duyệt. Bước tiếp theo cho đồ án có thể là thay kho dữ liệu mẫu bằng MySQL, bổ sung đăng nhập và quản lý đơn hàng.
