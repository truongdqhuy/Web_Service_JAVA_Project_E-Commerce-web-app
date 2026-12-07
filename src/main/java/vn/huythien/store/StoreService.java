package vn.huythien.store;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StoreService {
    private final JdbcTemplate jdbc;

    public StoreService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Product> products() {
        Map<Long, Product> products = new LinkedHashMap<>();
        jdbc.query("""
                SELECT p.*, c.name AS category, pi.image_url AS gallery_image
                FROM products p
                JOIN categories c ON c.id = p.category_id
                LEFT JOIN product_images pi ON pi.product_id = p.id
                ORDER BY p.id, pi.sort_order, pi.id
                """, row -> {
            long id = row.getLong("id");
            Product product = products.get(id);
            if (product == null) {
                product = new Product(id, row.getString("name"), row.getString("category"),
                        BigDecimal.valueOf(row.getLong("price")), BigDecimal.valueOf(row.getLong("old_price")),
                        row.getString("description"), row.getInt("stock"), row.getString("type"),
                        row.getString("icon"), row.getString("badge"), row.getDouble("rating"),
                        row.getInt("reviews"), row.getString("image_url"), new ArrayList<>());
                products.put(id, product);
            }
            String galleryImage = row.getString("gallery_image");
            if (galleryImage != null && !galleryImage.isBlank()) {
                product.imageUrls().add(galleryImage);
            }
        });

        return products.values().stream().map(product -> {
            if (product.imageUrls().isEmpty() && product.imageUrl() != null && !product.imageUrl().isBlank()) {
                product.imageUrls().add(product.imageUrl());
            }
            return new Product(product.id(), product.name(), product.category(), product.price(),
                    product.oldPrice(), product.description(), product.stock(), product.type(), product.icon(),
                    product.badge(), product.rating(), product.reviews(), product.imageUrl(),
                    List.copyOf(product.imageUrls()));
        }).toList();
    }

    public List<Category> categories() {
        return jdbc.query("SELECT name, icon, note FROM categories ORDER BY id",
                (row, index) -> new Category(row.getString("name"), row.getString("icon"), row.getString("note")));
    }

    public StoreOrder order(long id) {
        List<StoreOrder.Line> lines = jdbc.query("""
                SELECT product_id, product_name, quantity, unit_price
                FROM order_items WHERE order_id = ? ORDER BY product_id
                """, (row, index) -> line(row.getLong("product_id"), row.getString("product_name"),
                row.getInt("quantity"), row.getLong("unit_price")), id);

        return jdbc.query("SELECT * FROM orders WHERE id = ?", (row, index) -> new StoreOrder(
                id, row.getString("customer_name"), row.getString("phone"), row.getString("address"),
                lines, BigDecimal.valueOf(row.getLong("total")), row.getString("status"),
                Instant.parse(row.getString("created_at"))), id).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng " + id));
    }

    @Transactional
    public StoreOrder createOrder(OrderRequest request) {
        Map<Long, Long> quantities = new LinkedHashMap<>();
        for (OrderRequest.OrderItem item : request.items()) {
            quantities.merge(item.productId(), (long) item.quantity(), Long::sum);
        }

        List<StoreOrder.Line> lines = new ArrayList<>();
        for (var entry : quantities.entrySet()) {
            long productId = entry.getKey();
            long quantity = entry.getValue();
            int updated = jdbc.update("UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?",
                    quantity, productId, quantity);
            List<StoreOrder.Line> product = jdbc.query("SELECT name, price FROM products WHERE id = ?",
                    (row, index) -> line(productId, row.getString("name"), quantity, row.getLong("price")), productId);
            if (product.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tìm thấy sản phẩm " + productId);
            }
            StoreOrder.Line line = product.getFirst();
            if (updated == 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Sản phẩm không đủ tồn kho: " + line.productName());
            }
            lines.add(line);
        }

        BigDecimal total = lines.stream().map(StoreOrder.Line::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        Instant createdAt = Instant.now();
        Long id = jdbc.queryForObject("""
                INSERT INTO orders (customer_name, phone, address, total, status, created_at)
                VALUES (?, ?, ?, ?, 'RECEIVED', ?) RETURNING id
                """, Long.class, request.customerName(), request.phone(), request.address(),
                total.longValueExact(), createdAt.toString());

        jdbc.batchUpdate("""
                INSERT INTO order_items (order_id, product_id, product_name, quantity, unit_price)
                VALUES (?, ?, ?, ?, ?)
                """, lines.stream().map(line -> new Object[] {
                id, line.productId(), line.productName(), line.quantity(), line.unitPrice().longValueExact()
        }).toList());

        return new StoreOrder(id, request.customerName(), request.phone(), request.address(),
                List.copyOf(lines), total, "RECEIVED", createdAt);
    }

    private static StoreOrder.Line line(long productId, String name, long quantity, long price) {
        BigDecimal unitPrice = BigDecimal.valueOf(price);
        return new StoreOrder.Line(productId, name, quantity, unitPrice, unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    public record Category(String name, String icon, String note) { }

    public record StoreOrder(long id, String customerName, String phone, String address, List<Line> items,
                             BigDecimal total, String status, Instant createdAt) {
        public record Line(long productId, String productName, long quantity, BigDecimal unitPrice, BigDecimal lineTotal) { }
    }
}
