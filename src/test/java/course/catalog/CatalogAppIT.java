package course.catalog;

import com.vaadin.flow.spring.security.AuthenticationContext;
import java.math.BigDecimal;
import java.net.http.*;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
class CatalogAppIT {
    @Autowired MockMvc mvc;
    @Autowired ProductService service;
    @Autowired AuthenticationContext auth;
    final String url = "/api/v1/products";
    final String book = "{\"sku\":\"it-book\",\"name\":\"Java\",\"price\":99.95}";

    @Test
    void anonymousApiDoesNotRedirectToVaadin(@LocalServerPort int port) throws Exception {
        var uri = new URI("http", null, "localhost", port, url, null, null);
        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(HttpRequest.newBuilder(uri).build(), HttpResponse.BodyHandlers.ofString());
            assertEquals(401, response.statusCode());
        }
    }

    @Test
    void healthAndLogin() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP")).andExpect(jsonPath("$.components").doesNotExist());
        mvc.perform(get("/")).andExpect(redirectedUrl("/login"));
        mvc.perform(get(url)).andExpect(status().isUnauthorized());
        mvc.perform(post(url).with(httpBasic("user", "user123")).contentType("application/json").content(book))
                .andExpect(status().isForbidden());
    }

    @Test
    void createReadAndRejectDuplicate() throws Exception {
        var result = mvc.perform(post(url).with(httpBasic("admin", "admin123"))
                        .contentType("application/json").content(book))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber()).andReturn();
        String location = result.getResponse().getHeader("Location");
        mvc.perform(get(location).with(httpBasic("user", "user123")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(99.95));
        mvc.perform(post(url).with(httpBasic("admin", "admin123")).contentType("application/json")
                        .content(book.replace("it-book", " IT-BOOK ")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.error").exists());
    }

    @Test
    void badInputs() throws Exception {
        for (String body : new String[]{"{", "{}", book.replace("99.95", "-1")}) {
            mvc.perform(post(url).with(httpBasic("admin", "admin123")).contentType("application/json").content(body))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        }
        mvc.perform(get(url + "/-1").with(httpBasic("user", "user123"))).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void userCannotWriteEvenThroughService() {
        var item = new ProductRequest("A", "Java", BigDecimal.ZERO);
        assertThrows(AccessDeniedException.class, () -> service.create(item));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void uiAndRestShareProducts() throws Exception {
        var view = new MainView(service, auth);
        int before = view.grid.getListDataView().getItemCount();
        view.sku.setValue("IT-UI");
        view.name.setValue("Тетрадь");
        view.price.setValue("-1");
        view.save();
        assertEquals(before, view.grid.getListDataView().getItemCount());
        assertEquals("IT-UI", view.sku.getValue());

        view.price.setValue("39,95");
        view.save();
        assertEquals(before + 1, view.grid.getListDataView().getItemCount());
        mvc.perform(get(url).with(httpBasic("user", "user123")))
                .andExpect(jsonPath("$[?(@.sku == 'IT-UI')].price").value(org.hamcrest.Matchers.hasItem(39.95)));
    }
}
