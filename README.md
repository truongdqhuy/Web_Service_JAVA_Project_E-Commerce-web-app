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
- `GET /api/products` — danh sách sản phẩm và tồn kho từ SQLite.
- `GET /api/categories` — danh sách danh mục.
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

Sản phẩm và đơn hàng lưu trong SQLite. Giỏ hàng demo được lưu trong `localStorage` của trình duyệt.

## Các trang trong ứng dụng

- Trang chủ, danh mục/tìm kiếm, chi tiết sản phẩm và ưu đãi.
- Giỏ hàng, thanh toán demo, xác nhận đơn và tra cứu trạng thái.
- Tài khoản demo, danh sách yêu thích và công cụ gợi ý ráp PC.
- Tin công nghệ, giới thiệu Huy Thiện, hỗ trợ và chính sách mua hàng.

Các route dùng hash để Spring Boot phục vụ cùng một trang: `#/products`, `#/cart`, `#/checkout`, `#/track-order`, `#/account`, `#/favorites`, `#/pc-builder`, `#/news`, `#/support`, `#/policy`, `#/about`.

API tra cứu đơn: `GET /api/orders/{id}`. Tài khoản, yêu thích và giỏ hàng hiện là demo phía trình duyệt; chưa có xác thực máy chủ.

## SQLite và dữ liệu mẫu

Khởi động lần đầu tự tạo schema và nạp 6 danh mục, 44 sản phẩm (có cả mặt hàng hết kho) và 20 đơn hàng hư cấu với 5 trạng thái. Thử tra cứu mã đơn từ `1001` đến `1020`. Các lần khởi động sau giữ nguyên đơn và tồn kho đã cập nhật.

File mặc định là `./data/store.db`. Có thể đặt file ở ổ cục bộ ngoài thư mục đồng bộ bằng biến `STORE_DB_PATH`. Ví dụ PowerShell:

```powershell
$env:STORE_DB_PATH = Join-Path $env:LOCALAPPDATA "HuyThienStore/store.db"
mvn spring-boot:run
```
