package com.pricecomparison.app.service;

import com.pricecomparison.app.config.AppProperties;
import com.pricecomparison.app.entity.Product;
import com.pricecomparison.app.repository.ProductRepository;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class LocalDatasetIngestionService {
    private final AppProperties appProperties;
    private final ProductRepository productRepository;
    private final ProductGeneratorService productGeneratorService;

    public LocalDatasetIngestionService(
        AppProperties appProperties,
        ProductRepository productRepository,
        ProductGeneratorService productGeneratorService
    ) {
        this.appProperties = appProperties;
        this.productRepository = productRepository;
        this.productGeneratorService = productGeneratorService;
    }

    public Map<String, Integer> importConfiguredFiles() {
        Map<String, Integer> imported = new LinkedHashMap<>();
        AppProperties.LocalDatasets datasets = appProperties.getIngestion().getLocalDatasets();
        imported.put("flipkart", importFlipkart(datasets.getFlipkart()));
        imported.put("myntra", importMyntra(datasets.getMyntra()));
        imported.put("zepto", importZepto(datasets.getZepto()));
        return imported;
    }

    public int importFlipkart(String path) {
        if (!isValidFile(path)) {
            return 0;
        }
        int count = 0;
        try (
            InputStreamReader reader = new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8);
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build().parse(reader)
        ) {
            for (CSVRecord record : parser) {
                String pid = value(record, "pid");
                String productName = value(record, "product_name");
                BigDecimal price = toMoney(firstNonBlank(value(record, "discounted_price"), value(record, "retail_price")));
                if (pid.isBlank() || productName.isBlank() || price == null) {
                    continue;
                }

                String category = normalizeCategory(firstNonBlank(value(record, "product_category_tree"), "Fashion"));
                String subCategory = extractFlipkartSubCategory(value(record, "product_category_tree"));
                Product product = findOrCreate("FK-" + pid);
                product.setName(productName);
                product.setDescription(firstNonBlank(value(record, "description"), productName));
                product.setCategory(category);
                product.setSubCategory(subCategory);
                product.setBrand(firstNonBlank(value(record, "brand"), "Flipkart"));
                product.setImageUrl(productGeneratorService.selectProductImage(category, subCategory, productName, extractFirstImage(value(record, "image"))));
                product.setBasePrice(price);
                product.setRating(toRating(value(record, "product_rating")));
                product.setReviewCount(100);
                product.setSourceName("Flipkart CSV Import");
                product.setSourceReference(path);
                product.setLastSyncedAt(LocalDateTime.now());
                productRepository.save(product);
                productGeneratorService.upsertPrimaryListing(product, "Flipkart", price, BigDecimal.ZERO, value(record, "product_url"), true);
                productGeneratorService.populateMarketplaceData(product);
                count++;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to import Flipkart dataset: " + exception.getMessage(), exception);
        }
        return count;
    }

    public int importMyntra(String path) {
        if (!isValidFile(path)) {
            return 0;
        }
        int count = 0;
        try (
            InputStreamReader reader = new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8);
            CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build().parse(reader)
        ) {
            for (CSVRecord record : parser) {
                String id = value(record, "id");
                String name = value(record, "name");
                BigDecimal price = toMoney(value(record, "price"));
                if (id.isBlank() || name.isBlank() || price == null) {
                    continue;
                }

                String subCategory = inferMyntraSubCategory(name);
                String category = "Footwear".equals(subCategory) ? "Footwear" : "Fashion";
                Product product = findOrCreate("MY-" + id);
                product.setName(name);
                product.setDescription(name + " imported from Myntra marketplace data.");
                product.setCategory(category);
                product.setSubCategory(subCategory);
                product.setBrand(inferBrandFromName(name));
                product.setImageUrl(productGeneratorService.selectProductImage(category, subCategory, name, extractFirstImage(value(record, "img"))));
                product.setBasePrice(price);
                product.setRating(toRating(value(record, "rating")));
                product.setReviewCount(toInteger(value(record, "ratingTotal"), 0));
                product.setSourceName("Myntra CSV Import");
                product.setSourceReference(path);
                product.setLastSyncedAt(LocalDateTime.now());
                productRepository.save(product);
                productGeneratorService.upsertPrimaryListing(product, "Myntra", price, BigDecimal.ZERO, value(record, "purl"), true);
                productGeneratorService.populateMarketplaceData(product);
                count++;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to import Myntra dataset: " + exception.getMessage(), exception);
        }
        return count;
    }

    public int importZepto(String path) {
        if (!isValidFile(path)) {
            return 0;
        }
        int count = 0;
        DataFormatter formatter = new DataFormatter();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream(path))) {
            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                String sheetName = workbook.getSheetName(sheetIndex);
                XSSFSheet sheet = workbook.getSheetAt(sheetIndex);
                if (sheet == null || sheet.getPhysicalNumberOfRows() < 2) {
                    continue;
                }
                for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    if (sheet.getRow(rowIndex) == null) {
                        continue;
                    }
                    String name = formatter.formatCellValue(sheet.getRow(rowIndex).getCell(1));
                    BigDecimal price = toMoney(formatter.formatCellValue(sheet.getRow(rowIndex).getCell(2)));
                    if (name.isBlank() || price == null) {
                        continue;
                    }
                    String sku = "ZP-" + sheetName.replaceAll("\\s+", "-") + "-" + rowIndex;
                    String subCategory = formatter.formatCellValue(sheet.getRow(rowIndex).getCell(8));
                    Product product = findOrCreate(sku);
                    product.setName(name);
                    product.setDescription(name + " imported from Zepto offline/quick-commerce sheet.");
                    product.setCategory("Groceries");
                    product.setSubCategory(subCategory);
                    product.setBrand(inferBrandFromName(name));
                    product.setImageUrl(productGeneratorService.selectProductImage("Groceries", subCategory, name, formatter.formatCellValue(sheet.getRow(rowIndex).getCell(0))));
                    product.setBasePrice(price);
                    product.setRating(toRating(formatter.formatCellValue(sheet.getRow(rowIndex).getCell(4))));
                    product.setReviewCount(toInteger(formatter.formatCellValue(sheet.getRow(rowIndex).getCell(5)), 0));
                    product.setSourceName("Zepto XLSX Import");
                    product.setSourceReference(path + "#" + sheetName);
                    product.setLastSyncedAt(LocalDateTime.now());
                    productRepository.save(product);
                    productGeneratorService.upsertPrimaryListing(product, "Zepto", price, BigDecimal.ZERO, "", isAvailable(formatter.formatCellValue(sheet.getRow(rowIndex).getCell(7))));
                    productGeneratorService.populateMarketplaceData(product);
                    count++;
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to import Zepto dataset: " + exception.getMessage(), exception);
        }
        return count;
    }

    private Product findOrCreate(String sku) {
        return productRepository.findBySku(sku).orElseGet(() -> {
            Product product = new Product();
            product.setSku(sku);
            return product;
        });
    }

    private boolean isValidFile(String path) {
        return path != null && !path.isBlank() && new File(path).exists();
    }

    private String value(CSVRecord record, String header) {
        try {
            return record.isMapped(header) ? record.get(header).trim() : "";
        } catch (Exception ignored) {
            return "";
        }
    }

    private String extractFlipkartSubCategory(String categoryTree) {
        if (categoryTree == null || categoryTree.isBlank()) {
            return "General";
        }
        String clean = categoryTree.replace("[", "").replace("]", "").replace("\"", "");
        String[] parts = clean.split(">>");
        return parts[parts.length - 1].trim();
    }

    private String inferMyntraSubCategory(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("shoe") || lower.contains("sneaker") || lower.contains("sandal")) return "Footwear";
        if (lower.contains("dress") || lower.contains("kurta")) return "Women";
        if (lower.contains("shirt") || lower.contains("tshirt") || lower.contains("trouser") || lower.contains("jean")) return "Men";
        return "Fashion";
    }

    private String normalizeCategory(String raw) {
        String lower = raw == null ? "" : raw.toLowerCase();
        if (lower.contains("laptop")) return "Laptops";
        if (lower.contains("mobile") || lower.contains("phone")) return "Mobile phones";
        if (lower.contains("clothing")) return "Clothing";
        if (lower.contains("footwear")) return "Footwear";
        if (lower.contains("fashion")) return "Fashion";
        if (lower.contains("home")) return "Home appliances";
        return "Electronics";
    }

    private String inferBrandFromName(String name) {
        if (name == null || name.isBlank()) {
            return "Marketplace";
        }
        String[] parts = name.split("\\s+");
        return parts.length == 0 ? "Marketplace" : parts[0];
    }

    private String extractFirstImage(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String clean = raw.replace("[", "").replace("]", "").replace("\"", "");
        if (clean.contains(";")) {
            clean = clean.split(";")[0];
        }
        if (clean.contains(",")) {
            clean = clean.split(",")[0];
        }
        return clean.trim();
    }

    private BigDecimal toMoney(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String clean = value.replaceAll("[^0-9.]", "");
        if (clean.isBlank()) {
            return null;
        }
        return new BigDecimal(clean).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal toRating(String value) {
        if (value == null || value.isBlank() || value.toLowerCase().contains("no rating")) {
            return BigDecimal.valueOf(4.0).setScale(2, RoundingMode.HALF_UP);
        }
        return new BigDecimal(value.replaceAll("[^0-9.]", "")).setScale(2, RoundingMode.HALF_UP);
    }

    private int toInteger(String value, int fallback) {
        try {
            return Integer.parseInt(value.replaceAll("[^0-9]", ""));
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private boolean isAvailable(String value) {
        return value == null || value.isBlank() || value.equalsIgnoreCase("available");
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
