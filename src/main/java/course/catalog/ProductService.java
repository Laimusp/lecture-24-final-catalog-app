package course.catalog;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

record ProductResponse(long id, String sku, String name, BigDecimal price) {}

@Service
@Validated
@Transactional(readOnly = true)
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse create(@Valid ProductRequest request) {
        var product = products.saveAndFlush(new Product(request));
        return response(product);
    }

    public List<ProductResponse> all() {
        return products.findAllByOrderByIdAsc().stream().map(this::response).toList();
    }

    public ProductResponse find(long id) {
        return response(products.findById(id).orElseThrow());
    }

    private ProductResponse response(Product product) {
        return new ProductResponse(product.getId(), product.getSku(), product.getName(), product.getPrice());
    }
}
