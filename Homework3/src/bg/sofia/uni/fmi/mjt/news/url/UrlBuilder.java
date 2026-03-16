package bg.sofia.uni.fmi.mjt.news.url;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class UrlBuilder {
    private String scheme;
    private String domain;
    private String path;
    private final Map<String, String> queryParams;

    private UrlBuilder() {
        this.scheme = "https";
        this.queryParams = new LinkedHashMap<>();
    }

    public static UrlBuilder create() {
        return new UrlBuilder();
    }

    public UrlBuilder scheme(String scheme) {
        this.scheme = scheme;
        return this;
    }

    public UrlBuilder domain(String domain) {
        this.domain = domain;
        return this;
    }

    public UrlBuilder path(String path) {
        this.path = path;
        return this;
    }

    public UrlBuilder addQueryParam(String key, String value) {
        if (key != null && value != null && !value.isEmpty()) {
            this.queryParams.put(key, value);
        }
        return this;
    }

    public UrlBuilder addQueryParam(String key, int value) {
        if (key != null) {
            this.queryParams.put(key, String.valueOf(value));
        }
        return this;
    }

    public String build() {
        StringBuilder url = new StringBuilder();

        if (scheme != null && !scheme.isEmpty()) {
            url.append(scheme).append("://");
        }

        if (domain == null || domain.isEmpty()) {
            throw new IllegalStateException("Domain is required");
        }
        url.append(domain);

        if (path != null && !path.isEmpty()) {
            if (!path.startsWith("/")) {
                url.append("/");
            }
            url.append(path);
        }

        if (!queryParams.isEmpty()) {
            url.append("?");
            boolean first = true;
            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                if (!first) {
                    url.append("&");
                }
                url.append(encodeValue(entry.getKey()));
                url.append("=");
                url.append(encodeValue(entry.getValue()));
                first = false;
            }
        }

        return url.toString();
    }

    private String encodeValue(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

