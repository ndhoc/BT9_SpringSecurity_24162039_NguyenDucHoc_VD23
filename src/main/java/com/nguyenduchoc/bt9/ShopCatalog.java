package com.nguyenduchoc.bt9;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.json.JsonMapper;

/** Read-only copy of the BT5 catalog for the Spring Security exercises. */
public class ShopCatalog {
    private final List<Item> items;

    public ShopCatalog(JsonMapper json) {
        try (var input = new ClassPathResource("bt9/bt9-products.json").getInputStream()) {
            items = List.of(json.readValue(input, Item[].class));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load the BT5 product catalog", e);
        }
    }

    public List<Item> featured() {
        return items;
    }

    public List<String> categories() {
        return items.stream().map(Item::category).filter(java.util.Objects::nonNull).distinct().toList();
    }

    public List<Item> search(String keyword, String category) {
        String query = keyword.strip().toLowerCase(Locale.ROOT);
        return items.stream()
                .filter(item -> category.isBlank() || category.equals(item.category()))
                .filter(item -> item.name().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public Item find(int id) {
        return items.stream().filter(item -> item.id() == id).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sản phẩm không tồn tại"));
    }

    public record Item(int id, String name, BigDecimal price, String imageUrl, String description, String category) {
        public boolean isLocalImage() {
            return imageUrl != null && imageUrl.startsWith("/images/products/");
        }
    }
}
