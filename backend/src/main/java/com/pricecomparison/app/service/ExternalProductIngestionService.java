package com.pricecomparison.app.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.pricecomparison.app.config.AppProperties;
import com.pricecomparison.app.entity.Product;
import com.pricecomparison.app.repository.ProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ExternalProductIngestionService {
    private final WebClient webClient;
    private final AppProperties appProperties;
    private final ProductRepository productRepository;
    private final ProductGeneratorService productGeneratorService;

    public ExternalProductIngestionService(
        WebClient webClient,
        AppProperties appProperties,
        ProductRepository productRepository,
        ProductGeneratorService productGeneratorService
    ) {
        this.webClient = webClient;
        this.appProperties = appProperties;
        this.productRepository = productRepository;
        this.productGeneratorService = productGeneratorService;
    }

    public int importExternalProducts() {
        AtomicInteger count = new AtomicInteger();
        productGeneratorService.ensureChennaiStores();
        for (String url : appProperties.getIngestion().getExternalSources()) {
            try {
                JsonNode node = webClient.get().uri(url).retrieve().bodyToMono(JsonNode.class).block();
                if (node == null) {
                    continue;
                }
                JsonNode productsNode = node.has("products") ? node.get("products") : node;
                if (!productsNode.isArray()) {
                    continue;
                }
                Iterator<JsonNode> iterator = productsNode.elements();
                while (iterator.hasNext()) {
                    JsonNode item = iterator.next();
                    String sku = "EXT-" + item.path("id").asText(count.incrementAndGet() + "");
                    if (productRepository.findBySku(sku).isPresent()) {
                        continue;
                    }
                    String category = normalizeCategory(item.path("category").asText("Electronics"));
                    String subCategory = item.path("category").asText("General");
                    Product product = new Product();
                    product.setSku(sku);
                    product.setName(item.path("title").asText("Marketplace Product"));
                    product.setDescription(item.path("description").asText("Imported from public product API"));
                    product.setCategory(category);
                    product.setSubCategory(subCategory);
                    product.setBrand(item.path("brand").asText("Marketplace"));
                    product.setImageUrl(productGeneratorService.selectProductImage(category, subCategory, product.getName(), resolveImage(item)));
                    product.setBasePrice(BigDecimal.valueOf(item.path("price").asDouble(999.0)).setScale(2, RoundingMode.HALF_UP));
                    product.setRating(BigDecimal.valueOf(item.path("rating").asDouble(4.1)).setScale(2, RoundingMode.HALF_UP));
                    product.setReviewCount(item.path("stock").asInt(100));
                    product.setSourceName(url.contains("dummyjson") ? "DummyJSON API" : "FakeStore API");
                    product.setSourceReference(url);
                    product.setLastSyncedAt(LocalDateTime.now());
                    productRepository.save(product);
                    productGeneratorService.populateMarketplaceData(product);
                }
            } catch (Exception ignored) {
            }
        }
        return (int) productRepository.count();
    }

    private String resolveImage(JsonNode item) {
        if (item.has("thumbnail")) {
            return item.get("thumbnail").asText();
        }
        if (item.has("image")) {
            return item.get("image").asText();
        }
        if (item.has("images") && item.get("images").isArray() && !item.get("images").isEmpty()) {
            return item.get("images").get(0).asText();
        }
        return "";
    }

    private String normalizeCategory(String category) {
        String lower = category.toLowerCase();
        if (lower.contains("phone")) return "Mobile phones";
        if (lower.contains("laptop")) return "Laptops";
        if (lower.contains("shirt") || lower.contains("dress") || lower.contains("fashion")) return "Fashion";
        if (lower.contains("shoe") || lower.contains("foot")) return "Footwear";
        if (lower.contains("home") || lower.contains("kitchen")) return "Home appliances";
        if (lower.contains("cloth")) return "Clothing";
        return "Electronics";
    }
}
