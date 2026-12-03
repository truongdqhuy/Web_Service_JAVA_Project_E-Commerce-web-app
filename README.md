# Huy Thiện — cửa hàng công nghệ

Đồ án môn Hệ phân tán: web app bán hàng công nghệ với giao diện tự thiết kế, frontend HTML/CSS/JavaScript và backend Java Spring Boot REST.

## Chạy ứng dụng

Cần cài **JDK 25** và **Maven 3.8+**. Từ thư mục dự án, chạy:

```powershell
mvn spring-boot:run
```

Mở `http://localhost:9999`. Spring Boot phục vụ giao diện và API cùng một địa chỉ.

## API mẫu

- `GET /api/health` — trạng thái dịch vụ.
- `GET /api/products` — danh sách sản phẩm demo.
- `POST /api/orders` — tạo đơn hàng; cần `customerName`, `phone`, `address` và `items` (mỗi dòng gồm `productId`, `quantity`).

Ví dụ body đặt hàng:

```json
{
  "customerName": "Nguyễn Văn A",
  "phone": "0399987654",
  "address": "Quận Hải Châu, TP. Đà Nẵng",
  "items": [{ "productId": 1, "quantity": 1 }]
}
```

Đơn hàng hiện được lưu trong bộ nhớ để minh họa luồng REST; dữ liệu sẽ mất khi khởi động lại server. Giỏ hàng demo được lưu trong `localStorage` của trình duyệt. Bước tiếp theo cho đồ án có thể là thay kho dữ liệu mẫu bằng MySQL, bổ sung đăng nhập và quản lý đơn hàng.

## Các trang trong ứng dụng

- Trang chủ, danh mục/tìm kiếm, chi tiết sản phẩm và ưu đãi.
- Giỏ hàng, thanh toán demo, xác nhận đơn và tra cứu trạng thái.
- Tài khoản demo, danh sách yêu thích và công cụ gợi ý ráp PC.
- Tin công nghệ, giới thiệu Huy Thiện, hỗ trợ và chính sách mua hàng.

Các route dùng hash để Spring Boot phục vụ cùng một trang: `#/products`, `#/cart`, `#/checkout`, `#/track-order`, `#/account`, `#/favorites`, `#/pc-builder`, `#/news`, `#/support`, `#/policy`, `#/about`.

API tra cứu đơn: `GET /api/orders/{id}`. Tài khoản, yêu thích và giỏ hàng hiện là demo phía trình duyệt; chưa có xác thực hoặc cơ sở dữ liệu bền vững.
