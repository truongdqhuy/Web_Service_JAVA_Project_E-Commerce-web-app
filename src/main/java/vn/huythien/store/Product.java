package vn.huythien.store;

import java.math.BigDecimal;
import java.util.List;

public record Product(
        long id,
        String name,
        String category,
        BigDecimal price,
        BigDecimal oldPrice,
        String description,
        int stock,
        String type,
        String icon,
        String badge,
        double rating,
        int reviews,
        String imageUrl,
        List<String> imageUrls
) { }
