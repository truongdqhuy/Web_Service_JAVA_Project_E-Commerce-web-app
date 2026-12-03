package vn.huythien.store;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record OrderRequest(
        @NotBlank String customerName,
        @NotBlank @Pattern(regexp = "^[0-9+().\\s-]{9,20}$", message = "Số điện thoại không hợp lệ") String phone,
        @NotBlank String address,
        @NotEmpty List<@Valid OrderItem> items
) {
    public record OrderItem(@Positive long productId, @Positive int quantity) { }
}
