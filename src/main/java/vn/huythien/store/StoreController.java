package vn.huythien.store;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StoreController {
    private final StoreService store;

    public StoreController(StoreService store) {
        this.store = store;
    }

    @GetMapping("/products")
    public List<Product> products() {
        return store.products();
    }

    @GetMapping("/categories")
    public List<StoreService.Category> categories() {
        return store.categories();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "huy-thien-store");
    }

    @GetMapping("/orders/{id}")
    public StoreService.StoreOrder order(@PathVariable long id) {
        return store.order(id);
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public StoreService.StoreOrder createOrder(@Valid @RequestBody OrderRequest request) {
        return store.createOrder(request);
    }
}
