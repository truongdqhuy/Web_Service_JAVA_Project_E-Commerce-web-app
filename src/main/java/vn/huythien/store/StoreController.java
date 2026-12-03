package vn.huythien.store;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StoreController {
    private final List<Product> products = List.of(
            new Product(1, "Laptop CreatorBook Pro 14 — Core Ultra 7", "Laptop", money(32990000), money(35990000), "Laptop sáng tạo mỏng nhẹ, màn hình sắc nét.", 12),
            new Product(2, "Điện thoại Nova X — 256GB, màn hình AMOLED", "Điện thoại", money(18990000), money(20990000), "Điện thoại màn hình AMOLED, camera đa dụng.", 20),
            new Product(3, "Tai nghe SoundFlow Studio Wireless", "Phụ kiện", money(3490000), money(4290000), "Tai nghe không dây chống ồn chủ động.", 35),
            new Product(4, "Màn hình ViewPlus 27” QHD 165Hz", "Màn hình", money(6990000), money(7990000), "Màn hình QHD 165Hz cho làm việc và giải trí.", 14),
            new Product(5, "Bàn phím cơ KeyLab K87 RGB", "Phụ kiện", money(1590000), money(1990000), "Bàn phím cơ gọn gàng, đèn RGB.", 45),
            new Product(6, "Card đồ họa GeForce RTX 5070 Twin", "Linh kiện PC", money(18990000), BigDecimal.ZERO, "Card đồ họa hiệu năng cao cho PC.", 8),
            new Product(7, "Chuột không dây AirClick Pro", "Phụ kiện", money(890000), money(1090000), "Chuột không dây tiện dụng, pin lâu.", 60),
            new Product(8, "Laptop WorkMate 15 — Ryzen 7, 16GB", "Laptop", money(21990000), money(23990000), "Laptop đa nhiệm cho học tập và công việc.", 10),
            new Product(9, "Router Mesh AirWave Wi-Fi 7", "Thiết bị mạng", money(2890000), money(3290000), "Router Wi-Fi 7 mesh cho kết nối ổn định trong nhà.", 18)
    );
    private final AtomicLong orderIds = new AtomicLong(1000);
    private final Map<Long, StoreOrder> orders = new ConcurrentHashMap<>();

    @GetMapping("/products")
    public List<Product> products() { return products; }

    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("status", "ok", "service", "huy-thien-store"); }

    @GetMapping("/orders/{id}")
    public StoreOrder order(@PathVariable long id) {
        StoreOrder order = orders.get(id);
        if (order == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng " + id);
        return order;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public StoreOrder createOrder(@Valid @RequestBody OrderRequest request) {
        List<StoreOrder.Line> lines = request.items().stream().map(item -> {
            Product product = products.stream().filter(p -> p.id() == item.productId()).findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tìm thấy sản phẩm " + item.productId()));
            if (item.quantity() > product.stock()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Sản phẩm không đủ tồn kho: " + product.name());
            return new StoreOrder.Line(product.id(), product.name(), item.quantity(), product.price(), product.price().multiply(BigDecimal.valueOf(item.quantity())));
        }).toList();
        BigDecimal total = lines.stream().map(StoreOrder.Line::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        StoreOrder order = new StoreOrder(orderIds.incrementAndGet(), request.customerName(), request.phone(), request.address(), lines, total, "RECEIVED", Instant.now());
        orders.put(order.id(), order);
        return order;
    }

    private static BigDecimal money(long amount) { return BigDecimal.valueOf(amount); }

    public record StoreOrder(long id, String customerName, String phone, String address, List<Line> items,
                             BigDecimal total, String status, Instant createdAt) {
        public record Line(long productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) { }
    }
}
