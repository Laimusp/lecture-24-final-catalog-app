package course.catalog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.ConstraintViolationException;
import java.math.BigDecimal;
import org.springframework.dao.DataIntegrityViolationException;

@Route("")
@RolesAllowed({"USER", "ADMIN"})
public class MainView extends VerticalLayout {
    final TextField sku = new TextField("Артикул");
    final TextField name = new TextField("Название");
    final TextField price = new TextField("Цена в рублях");
    final Span status = new Span();
    final Grid<ProductResponse> grid = new Grid<>();
    private final ProductService service;

    public MainView(ProductService service, AuthenticationContext auth) {
        this.service = service;
        if (auth.hasRole("ADMIN")) {
            price.setHelperText("Например, 99,95");
            status.getElement().setAttribute("role", "status");
            add(sku, name, price, new Button("Добавить", e -> save()), status);
        }
        grid.addColumn(ProductResponse::sku).setHeader("Артикул");
        grid.addColumn(ProductResponse::name).setHeader("Название");
        grid.addColumn(ProductResponse::price).setHeader("Цена");
        grid.setItems(service.all());
        add(new Button("Выйти", e -> auth.logout()), grid);
    }

    void save() {
        try {
            var amount = new BigDecimal(price.getValue().strip().replace(',', '.'));
            var request = new ProductRequest(sku.getValue(), name.getValue(), amount);
            service.create(request);
            grid.setItems(service.all());
            sku.clear();
            name.clear();
            price.clear();
            sku.focus();
            status.setText("Товар добавлен");
        } catch (NumberFormatException e) {
            status.setText("Введите цену числом");
            price.focus();
        } catch (ConstraintViolationException e) {
            var error = e.getConstraintViolations().iterator().next();
            status.setText(error.getMessage());
            String path = error.getPropertyPath().toString();
            if (path.endsWith("sku")) {
                sku.focus();
            } else if (path.endsWith("name")) {
                name.focus();
            } else {
                price.focus();
            }
        } catch (DataIntegrityViolationException e) {
            status.setText("Артикул уже занят");
            sku.focus();
        }
    }
}
