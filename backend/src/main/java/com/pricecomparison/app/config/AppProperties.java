package com.pricecomparison.app.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Jwt jwt = new Jwt();
    private Cors cors = new Cors();
    private Ingestion ingestion = new Ingestion();
    private Notifications notifications = new Notifications();

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long expirationMs;
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class Ingestion {
        private boolean enabled;
        private int minimumProducts;
        private List<String> externalSources = new ArrayList<>();
        private boolean localDatasetImportEnabled;
        private LocalDatasets localDatasets = new LocalDatasets();
    }

    @Getter
    @Setter
    public static class LocalDatasets {
        private String flipkart;
        private String myntra;
        private String zepto;
    }

    @Getter
    @Setter
    public static class Notifications {
        private boolean enabled;
        private long checkIntervalMs;
    }
}
