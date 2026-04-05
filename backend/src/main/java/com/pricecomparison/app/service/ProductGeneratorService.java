package com.pricecomparison.app.service;

import com.pricecomparison.app.entity.OfflineStore;
import com.pricecomparison.app.entity.PlatformListing;
import com.pricecomparison.app.entity.PriceHistory;
import com.pricecomparison.app.entity.Product;
import com.pricecomparison.app.entity.StoreInventory;
import com.pricecomparison.app.repository.OfflineStoreRepository;
import com.pricecomparison.app.repository.PlatformListingRepository;
import com.pricecomparison.app.repository.PriceHistoryRepository;
import com.pricecomparison.app.repository.ProductRepository;
import com.pricecomparison.app.repository.StoreInventoryRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductGeneratorService {
    private static final String[] CATEGORIES = {
        "Electronics", "Mobile phones", "Laptops", "Clothing", "Home appliances", "Fashion", "Footwear"
    };
    private static final String[][] SUB_CATEGORIES = {
        {"Smart TV", "Headphones", "Smartwatch", "Speaker", "Camera", "Tablet"},
        {"Android", "iPhone", "Feature Phone", "Gaming Phone"},
        {"Ultrabook", "Gaming Laptop", "Business Laptop", "Student Laptop"},
        {"Men", "Women", "Kids", "Casual Wear", "Ethnic Wear"},
        {"Mixer", "Refrigerator", "Air Fryer", "Vacuum Cleaner", "Washing Machine"},
        {"Handbag", "Watch", "Perfume", "Sunglasses", "Jacket"},
        {"Running", "Sneakers", "Formal", "Sandals", "Boots"}
    };
    private static final String[][] CATEGORY_BRANDS = {
        {"Sony", "LG", "Boat", "Philips", "Samsung", "Canon"},
        {"Samsung", "Apple", "OnePlus", "Realme", "Mi", "Vivo"},
        {"HP", "Dell", "Lenovo", "Asus", "Acer", "Apple"},
        {"Levis", "Allen Solly", "Wrogn", "H&M", "Max", "Van Heusen"},
        {"Whirlpool", "Philips", "Prestige", "Samsung", "LG", "Havells"},
        {"Zara", "Mango", "Fossil", "Titan", "Biba", "Guess"},
        {"Nike", "Adidas", "Puma", "Bata", "Skechers", "Woodland"}
    };
    private static final String[][] MODEL_WORDS = {
        {"Ultra", "Pulse", "Vision", "Aura", "Studio", "Sync"},
        {"Pro", "Max", "Neo", "Turbo", "Edge", "Prime"},
        {"Air", "Core", "Elite", "Flex", "Book", "X"},
        {"Classic", "Urban", "Ease", "Trend", "Fit", "Daily"},
        {"Smart", "Fresh", "Pro", "Home", "Power", "Lite"},
        {"Glow", "Style", "Signature", "Luxe", "Muse", "Nova"},
        {"Sprint", "Stride", "Flex", "Rush", "Comfort", "Trail"}
    };
    private static final String[] CATEGORY_IMAGES = {
        "https://images.unsplash.com/photo-1519389950473-47ba0277781c?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1483985988355-763728e1935b?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1586208958839-06c17cacdf08?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1529139574466-a303027c1d8b?auto=format&fit=crop&w=900&q=80",
        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80"
    };
    private static final String IMAGE_CLOTHING_MEN = "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=900&q=80";
    private static final String IMAGE_CLOTHING_WOMEN = "https://images.unsplash.com/photo-1496747611176-843222e1e57c?auto=format&fit=crop&w=900&q=80";
    private static final String IMAGE_CLOTHING_KIDS = "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=900&q=80";
    private static final String IMAGE_FASHION_WATCH = "https://images.unsplash.com/photo-1523170335258-f5ed11844a49?auto=format&fit=crop&w=900&q=80";
    private static final String IMAGE_FASHION_BAG = "https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=900&q=80";
    private static final String IMAGE_FASHION_PERFUME = "https://images.unsplash.com/photo-1594035910387-fea47794261f?auto=format&fit=crop&w=900&q=80";
    private static final String IMAGE_HOME_KITCHEN = "https://images.unsplash.com/photo-1574269909862-7e1d70bb8078?auto=format&fit=crop&w=900&q=80";
    private static final String IMAGE_HOME_FRIDGE = "https://images.unsplash.com/photo-1584568694244-14fbdf83bd30?auto=format&fit=crop&w=900&q=80";
    private static final String[] DEFAULT_PLATFORM_SET = {"Amazon", "Flipkart", "Myntra"};

    private final ProductRepository productRepository;
    private final PlatformListingRepository platformListingRepository;
    private final OfflineStoreRepository offlineStoreRepository;
    private final StoreInventoryRepository storeInventoryRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final Random random = new Random();

    public ProductGeneratorService(
        ProductRepository productRepository,
        PlatformListingRepository platformListingRepository,
        OfflineStoreRepository offlineStoreRepository,
        StoreInventoryRepository storeInventoryRepository,
        PriceHistoryRepository priceHistoryRepository
    ) {
        this.productRepository = productRepository;
        this.platformListingRepository = platformListingRepository;
        this.offlineStoreRepository = offlineStoreRepository;
        this.storeInventoryRepository = storeInventoryRepository;
        this.priceHistoryRepository = priceHistoryRepository;
    }

    public int generateIfNeeded(int targetCount) {
        ensureChennaiStores();
        int minimumPerCategory = Math.max(80, targetCount / (CATEGORIES.length * 2));
        long nextIndex = productRepository.count() + 1;
        nextIndex = ensureCategoryCoverage(minimumPerCategory, nextIndex);

        long existing = productRepository.count();
        if (existing < targetCount) {
            int toGenerate = targetCount - (int) existing;
            for (int i = 0; i < toGenerate; i++) {
                Product product = buildProduct(nextIndex + i, (int) ((nextIndex + i - 1) % CATEGORIES.length), i);
                productRepository.save(product);
                populateMarketplaceData(product);
            }
        }

        nextIndex = productRepository.count() + 1;
        ensureCategoryCoverage(minimumPerCategory, nextIndex);
        return (int) productRepository.count();
    }

    private long ensureCategoryCoverage(int minimumPerCategory, long nextIndex) {
        Map<String, Long> categoryCounts = currentCategoryCounts();
        for (int categoryIndex = 0; categoryIndex < CATEGORIES.length; categoryIndex++) {
            String category = CATEGORIES[categoryIndex];
            long count = categoryCounts.getOrDefault(category, 0L);
            while (count < minimumPerCategory) {
                Product product = buildProduct(nextIndex++, categoryIndex, (int) count);
                productRepository.save(product);
                populateMarketplaceData(product);
                count++;
            }
        }
        return nextIndex;
    }

    private Map<String, Long> currentCategoryCounts() {
        Map<String, Long> counts = new HashMap<>();
        for (Product product : productRepository.findAll()) {
            counts.merge(product.getCategory(), 1L, Long::sum);
        }
        return counts;
    }

    public void ensureChennaiStores() {
        if (offlineStoreRepository.count() > 0) {
            return;
        }

        List<OfflineStore> stores = new ArrayList<>();
        stores.add(store("Viveks Anna Nagar", "Electronics stores", "2nd Avenue, Anna Nagar, Chennai", "044-42001111", 13.0850, 80.2101, "Near Anna Arch"));
        stores.add(store("Poorvika T Nagar", "Electronics stores", "Usman Road, T Nagar, Chennai", "044-42112233", 13.0418, 80.2337, "Near Panagal Park"));
        stores.add(store("Saravana Stores Purasawalkam", "Shopping malls", "Purasawalkam High Road, Chennai", "044-43556677", 13.0982, 80.2633, "Opposite shopping district"));
        stores.add(store("Lifestyle Express Avenue", "Fashion", "Express Avenue Mall, Royapettah, Chennai", "044-40123456", 13.0603, 80.2645, "Inside Express Avenue"));
        stores.add(store("Reliance Digital Velachery", "Electronics stores", "100 Feet Bypass Road, Velachery, Chennai", "044-39880011", 12.9809, 80.2205, "Near Phoenix Marketcity"));
        stores.add(store("Chennai Silks Chromepet", "Clothing stores", "GST Road, Chromepet, Chennai", "044-22334455", 12.9524, 80.1402, "Near railway station"));
        stores.add(store("Nilgiris Adyar", "Supermarkets", "LB Road, Adyar, Chennai", "044-24998877", 13.0067, 80.2574, "Close to Adyar signal"));
        stores.add(store("Spencer Plaza", "Shopping malls", "Mount Road, Chennai", "044-28492211", 13.0622, 80.2619, "Anna Salai"));
        stores.add(store("Phoenix Marketcity", "Shopping malls", "Velachery Main Road, Chennai", "044-66376600", 12.9950, 80.2167, "Near Velachery flyover"));
        stores.add(store("VR Chennai", "Shopping malls", "Jawaharlal Nehru Road, Anna Nagar West, Chennai", "044-66556666", 13.0796, 80.1948, "Near Thirumangalam"));
        stores.add(store("Croma Nungambakkam", "Electronics stores", "Village Road, Nungambakkam, Chennai", "044-46201234", 13.0608, 80.2414, "Near Loyola College"));
        stores.add(store("Sangeetha Mobiles Tambaram", "Electronics stores", "Velachery Road, Tambaram, Chennai", "044-40007890", 12.9249, 80.1000, "Near Tambaram bus stand"));
        stores.add(store("Pothys T Nagar", "Clothing stores", "Ranganathan Street, T Nagar, Chennai", "044-28151111", 13.0360, 80.2303, "Near T Nagar railway station"));
        stores.add(store("Max Marina Mall", "Fashion", "OMR, Egattur, Chennai", "044-47474747", 12.8326, 80.2282, "Inside Marina Mall"));
        stores.add(store("Bata Mogappair", "Footwear", "Mogappair West Main Road, Chennai", "044-26530011", 13.0832, 80.1730, "Near Mogappair signal"));
        stores.add(store("Nike Store Anna Nagar", "Footwear", "12th Main Road, Anna Nagar, Chennai", "044-45557711", 13.0862, 80.2108, "Near Anna Nagar Tower"));
        stores.add(store("Ratna Stores Triplicane", "Home appliances", "Pycrofts Road, Triplicane, Chennai", "044-28552211", 13.0568, 80.2760, "Near Marina stretch"));
        stores.add(store("Big Bazaar Perungudi", "Supermarkets", "OMR, Perungudi, Chennai", "044-61234567", 12.9647, 80.2456, "Near toll plaza"));
        stores.add(store("Zepto Micro Store OMR", "Supermarkets", "Thoraipakkam, OMR, Chennai", "044-50009900", 12.9404, 80.2361, "Near OMR service road"));
        stores.add(store("Freshmart Porur", "Supermarkets", "Arcot Road, Porur, Chennai", "044-24761122", 13.0358, 80.1550, "Near Porur junction"));
        offlineStoreRepository.saveAll(stores);
    }

    public void populateMarketplaceData(Product product) {
        ensureChennaiStores();
        product.setImageUrl(selectProductImage(product.getCategory(), product.getSubCategory(), product.getName(), product.getImageUrl()));
        productRepository.save(product);
        ensureSimulatedListings(product);
        ensureStoreInventory(product);
    }

    public void upsertPrimaryListing(Product product, String platformName, BigDecimal price, BigDecimal shippingCost, String productUrl, boolean inStock) {
        PlatformListing listing = platformListingRepository.findByProductIdAndPlatformName(product.getId(), platformName).orElseGet(PlatformListing::new);
        listing.setProduct(product);
        listing.setPlatformName(platformName);
        listing.setPrice(price);
        listing.setShippingCost(shippingCost);
        listing.setInStock(inStock);
        listing.setProductUrl(resolveMarketplaceUrl(platformName, product, productUrl));
        listing.setLastUpdated(LocalDateTime.now());
        platformListingRepository.save(listing);
        saveHistory(product, "ONLINE", platformName, price.add(shippingCost));
    }

    @Transactional
    public void normalizeListingUrls() {
        for (PlatformListing listing : platformListingRepository.findAll()) {
            String normalizedUrl = resolveMarketplaceUrl(listing.getPlatformName(), listing.getProduct(), listing.getProductUrl());
            if (!normalizedUrl.equals(listing.getProductUrl())) {
                listing.setProductUrl(normalizedUrl);
                listing.setLastUpdated(LocalDateTime.now());
                platformListingRepository.save(listing);
            }
        }
    }

    @Transactional
    public void normalizeProductImages() {
        for (Product product : productRepository.findAll()) {
            String normalizedImage = selectProductImage(product.getCategory(), product.getSubCategory(), product.getName(), product.getImageUrl());
            if (!normalizedImage.equals(product.getImageUrl())) {
                product.setImageUrl(normalizedImage);
                product.setLastSyncedAt(LocalDateTime.now());
                productRepository.save(product);
            }
        }
    }

    public String selectProductImage(String category, String subCategory, String productName, String preferredUrl) {
        if (isUsableImageUrl(category, subCategory, productName, preferredUrl)) {
            return preferredUrl;
        }

        String key = ((category == null ? "" : category) + " " + (subCategory == null ? "" : subCategory) + " " + (productName == null ? "" : productName)).toLowerCase();
        if (key.contains("shoe") || key.contains("sneaker") || key.contains("sandal") || key.contains("boot") || key.contains("footwear")) return CATEGORY_IMAGES[6];
        if (key.contains("watch")) return IMAGE_FASHION_WATCH;
        if (key.contains("handbag") || key.contains("bag")) return IMAGE_FASHION_BAG;
        if (key.contains("perfume")) return IMAGE_FASHION_PERFUME;
        if (key.contains("women") || key.contains("dress") || key.contains("kurta") || key.contains("fashion")) return IMAGE_CLOTHING_WOMEN;
        if (key.contains("men") || key.contains("shirt") || key.contains("trouser") || key.contains("casual wear") || key.contains("ethnic wear")) return IMAGE_CLOTHING_MEN;
        if (key.contains("kid")) return IMAGE_CLOTHING_KIDS;
        if (key.contains("refrigerator") || key.contains("fridge")) return IMAGE_HOME_FRIDGE;
        if (key.contains("mixer") || key.contains("air fryer") || key.contains("vacuum") || key.contains("washing machine") || key.contains("home appliance")) return IMAGE_HOME_KITCHEN;
        if (key.contains("laptop") || key.contains("ultrabook")) return CATEGORY_IMAGES[2];
        if (key.contains("phone") || key.contains("iphone") || key.contains("android")) return CATEGORY_IMAGES[1];
        if (key.contains("tv") || key.contains("speaker") || key.contains("camera") || key.contains("headphone") || key.contains("smartwatch") || key.contains("electronics")) return CATEGORY_IMAGES[0];

        return switch ((category == null ? "" : category).toLowerCase()) {
            case "mobile phones" -> CATEGORY_IMAGES[1];
            case "laptops" -> CATEGORY_IMAGES[2];
            case "clothing" -> IMAGE_CLOTHING_MEN;
            case "home appliances" -> IMAGE_HOME_KITCHEN;
            case "fashion" -> CATEGORY_IMAGES[5];
            case "footwear" -> CATEGORY_IMAGES[6];
            default -> CATEGORY_IMAGES[0];
        };
    }

    private boolean isUsableImageUrl(String category, String subCategory, String productName, String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return false;
        }
        String lower = imageUrl.toLowerCase();
        if (!(lower.startsWith("http://") || lower.startsWith("https://"))) {
            return false;
        }
        if (lower.contains("1x1") || lower.contains("placeholder") || lower.contains("default") || lower.contains("null")) {
            return false;
        }

        String key = ((category == null ? "" : category) + " " + (subCategory == null ? "" : subCategory) + " " + (productName == null ? "" : productName)).toLowerCase();
        boolean expectsMobile = key.contains("phone") || key.contains("iphone") || key.contains("android") || "mobile phones".equalsIgnoreCase(category);
        boolean isKnownMobileImage = lower.contains("photo-1511707171634-5f897ff02aa9");
        if (!expectsMobile && isKnownMobileImage) {
            return false;
        }
        return true;
    }

    private void ensureSimulatedListings(Product product) {
        List<PlatformListing> existingListings = platformListingRepository.findByProductId(product.getId());
        for (String platform : DEFAULT_PLATFORM_SET) {
            boolean exists = existingListings.stream().anyMatch(listing -> platform.equalsIgnoreCase(listing.getPlatformName()));
            if (exists) {
                continue;
            }
            BigDecimal price = applyVariance(product.getBasePrice(), 0.20);
            PlatformListing listing = new PlatformListing();
            listing.setProduct(product);
            listing.setPlatformName(platform);
            listing.setPrice(price);
            listing.setShippingCost(BigDecimal.valueOf(random.nextInt(200)).setScale(2, RoundingMode.HALF_UP));
            listing.setInStock(random.nextDouble() > 0.08);
            listing.setProductUrl(resolveMarketplaceUrl(platform, product, ""));
            platformListingRepository.save(listing);
            saveHistory(product, "ONLINE", platform, price.add(listing.getShippingCost()));
        }
    }

    private void ensureStoreInventory(Product product) {
        if (!storeInventoryRepository.findByProductId(product.getId()).isEmpty()) {
            return;
        }
        for (OfflineStore store : offlineStoreRepository.findAll()) {
            if (random.nextDouble() > 0.58) {
                continue;
            }
            BigDecimal price = applyVariance(product.getBasePrice(), 0.15);
            StoreInventory inventory = new StoreInventory();
            inventory.setProduct(product);
            inventory.setStore(store);
            inventory.setPrice(price);
            inventory.setStock(1 + random.nextInt(40));
            inventory.setAvailable(true);
            inventory.setLastUpdated(LocalDateTime.now());
            storeInventoryRepository.save(inventory);
            saveHistory(product, "OFFLINE", store.getName(), price);
        }
    }

    private OfflineStore store(String name, String category, String address, String phone, double lat, double lng, String landmark) {
        OfflineStore store = new OfflineStore();
        store.setName(name);
        store.setCategory(category);
        store.setAddress(address);
        store.setPhoneNumber(phone);
        store.setLatitude(lat);
        store.setLongitude(lng);
        store.setLandmark(landmark);
        return store;
    }

    private Product buildProduct(long index, int categoryIndex, int ordinalWithinCategory) {
        String category = CATEGORIES[categoryIndex];
        String subCategory = SUB_CATEGORIES[categoryIndex][ordinalWithinCategory % SUB_CATEGORIES[categoryIndex].length];
        String brand = CATEGORY_BRANDS[categoryIndex][(ordinalWithinCategory + categoryIndex) % CATEGORY_BRANDS[categoryIndex].length];
        String modelWord = MODEL_WORDS[categoryIndex][(ordinalWithinCategory + (int) index) % MODEL_WORDS[categoryIndex].length];
        BigDecimal price = priceForCategory(categoryIndex);
        int serial = 100 + (int) (index % 9000);

        Product product = new Product();
        product.setSku("SKU-" + String.format("%05d", index));
        product.setName(brand + " " + modelWord + " " + subCategory + " " + serial);
        product.setDescription(descriptionFor(category, subCategory, brand));
        product.setCategory(category);
        product.setSubCategory(subCategory);
        product.setBrand(brand);
        product.setBasePrice(price);
        product.setRating(BigDecimal.valueOf(3.6 + (random.nextDouble() * 1.3)).setScale(2, RoundingMode.HALF_UP));
        product.setReviewCount(80 + random.nextInt(4500));
        product.setImageUrl(selectProductImage(category, subCategory, product.getName(), null));
        product.setSourceName("Generated Marketplace Feed");
        product.setSourceReference("generator");
        product.setLastSyncedAt(LocalDateTime.now());
        return product;
    }

    private BigDecimal priceForCategory(int categoryIndex) {
        return switch (categoryIndex) {
            case 0 -> BigDecimal.valueOf(1500 + random.nextInt(90000)).setScale(2, RoundingMode.HALF_UP);
            case 1 -> BigDecimal.valueOf(5000 + random.nextInt(120000)).setScale(2, RoundingMode.HALF_UP);
            case 2 -> BigDecimal.valueOf(25000 + random.nextInt(160000)).setScale(2, RoundingMode.HALF_UP);
            case 3 -> BigDecimal.valueOf(699 + random.nextInt(12000)).setScale(2, RoundingMode.HALF_UP);
            case 4 -> BigDecimal.valueOf(1800 + random.nextInt(85000)).setScale(2, RoundingMode.HALF_UP);
            case 5 -> BigDecimal.valueOf(999 + random.nextInt(18000)).setScale(2, RoundingMode.HALF_UP);
            default -> BigDecimal.valueOf(799 + random.nextInt(15000)).setScale(2, RoundingMode.HALF_UP);
        };
    }

    private String descriptionFor(String category, String subCategory, String brand) {
        return brand + " " + subCategory + " in the " + category + " category with marketplace offers, Chennai offline availability, and live SmartPrice Sync tracking.";
    }

    private BigDecimal applyVariance(BigDecimal basePrice, double variance) {
        double factor = 1 - variance + (random.nextDouble() * variance * 2);
        return basePrice.multiply(BigDecimal.valueOf(factor)).setScale(2, RoundingMode.HALF_UP);
    }

    private String resolveMarketplaceUrl(String platformName, Product product, String preferredUrl) {
        if (preferredUrl != null && !preferredUrl.isBlank() && !preferredUrl.contains("example.com")) {
            if (preferredUrl.startsWith("http://") || preferredUrl.startsWith("https://")) {
                return preferredUrl;
            }
            if (preferredUrl.startsWith("/")) {
                return platformBaseUrl(platformName) + preferredUrl;
            }
        }

        String query = URLEncoder.encode(product.getName() + " " + product.getBrand(), StandardCharsets.UTF_8);
        return switch (platformName.toLowerCase()) {
            case "amazon" -> "https://www.amazon.in/s?k=" + query;
            case "flipkart" -> "https://www.flipkart.com/search?q=" + query;
            case "myntra" -> "https://www.myntra.com/" + query;
            case "zepto" -> "https://www.zeptonow.com/search?query=" + query;
            default -> "https://www.google.com/search?q=" + query;
        };
    }

    private String platformBaseUrl(String platformName) {
        return switch (platformName.toLowerCase()) {
            case "amazon" -> "https://www.amazon.in";
            case "flipkart" -> "https://www.flipkart.com";
            case "myntra" -> "https://www.myntra.com";
            case "zepto" -> "https://www.zeptonow.com";
            default -> "https://www.google.com";
        };
    }

    private void saveHistory(Product product, String sourceType, String sourceName, BigDecimal price) {
        PriceHistory history = new PriceHistory();
        history.setProduct(product);
        history.setSourceType(sourceType);
        history.setSourceName(sourceName);
        history.setPrice(price);
        priceHistoryRepository.save(history);
    }
}
