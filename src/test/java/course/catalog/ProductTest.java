package course.catalog;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {
    final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void normalizeAndKeepKopecks() {
        var request = new ProductRequest(" a1 ", " Java ", new BigDecimal("199.9"));
        var product = new Product(request);
        assertEquals("A1", product.getSku());
        assertEquals("Java", product.getName());
        assertEquals(new BigDecimal("199.90"), product.getPrice());
    }

    @Test
    void priceFitsDatabaseColumn() {
        for (String value : new String[]{"-1", "0.001", "10000000000"}) {
            var request = new ProductRequest("A", "Java", new BigDecimal(value));
            assertFalse(validator.validate(request).isEmpty());
        }
        assertTrue(validator.validate(new ProductRequest("A", "Java", BigDecimal.ZERO)).isEmpty());
    }

    @Test
    void missingValues() {
        assertEquals(3, validator.validate(new ProductRequest(" ", null, null)).size());
    }
}
