package vn.huythien.store;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
class ProductSchemaMigration implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    ProductSchemaMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        var columns = jdbc.queryForList("PRAGMA table_info(products)").stream()
                .map(row -> row.get("name").toString()).toList();
        if (!columns.contains("image_url")) {
            jdbc.execute("ALTER TABLE products ADD COLUMN image_url TEXT NOT NULL DEFAULT ''");
        }
    }
}
