package course.catalog;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sku;
    private String name;
    @Column(precision = 12, scale = 2)
    private BigDecimal price;

    protected Product() {}

    public Product(ProductRequest request) {
        this.sku = request.sku();
        this.name = request.name();
        this.price = request.price().setScale(2);
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
}
