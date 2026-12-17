package course.catalog;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Locale;

public record ProductRequest(
        @NotBlank(message = "Введите артикул")
        @Size(max = 64, message = "Артикул длиннее 64 символов") String sku,
        @NotBlank(message = "Введите название")
        @Size(max = 200, message = "Название длиннее 200 символов") String name,
        @NotNull(message = "Введите цену")
        @PositiveOrZero(message = "Цена не может быть отрицательной")
        @Digits(integer = 10, fraction = 2, message = "Допустимы 10 цифр до точки и две после") BigDecimal price) {

    public ProductRequest {
        if (sku != null) {
            sku = sku.strip().toUpperCase(Locale.ROOT);
        }
        if (name != null) {
            name = name.strip();
        }
    }
}
