package bg.sofia.uni.fmi.mjt.news.client;

import bg.sofia.uni.fmi.mjt.news.exception.ApiKeyMissingException;
import bg.sofia.uni.fmi.mjt.news.exception.InvalidParameterException;
import bg.sofia.uni.fmi.mjt.news.exception.NewsApiException;
import bg.sofia.uni.fmi.mjt.news.exception.RateLimitException;
import bg.sofia.uni.fmi.mjt.news.exception.ServerErrorException;
import bg.sofia.uni.fmi.mjt.news.exception.UnauthorizedException;
import bg.sofia.uni.fmi.mjt.news.url.UrlBuilder;
import bg.sofia.uni.fmi.mjt.news.model.Article;
import bg.sofia.uni.fmi.mjt.news.model.NewsResponse;
import bg.sofia.uni.fmi.mjt.news.query.NewsQuery;
import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HttpNewsFeedClient implements NewsFeedClient {
    private static final String DOMAIN = "newsapi.org";
    private static final String PATH = "/v2/top-headlines";
    private static final int DEFAULT_PAGE_SIZE = 20;

    private final HttpClient httpClient;
    private final String apiKey;
    private final Gson gson;
    private final Map<String, NewsResponse> cache;

    public HttpNewsFeedClient(String apiKey) {
        this(HttpClient.newHttpClient(), apiKey);
    }

    public HttpNewsFeedClient(HttpClient httpClient, String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API key cannot be null or empty");
        }
        this.httpClient = httpClient;
        this.apiKey = apiKey;
        this.gson = new Gson();
        this.cache = new HashMap<>();
    }

    @Override
    public List<Article> getTopHeadlines(NewsQuery query) throws NewsApiException {
        if (query == null) {
            throw new IllegalArgumentException("Query cannot be null");
        }

        String url = buildUrl(query);

        if (cache.containsKey(url)) {
            return cache.get(url).getArticles();
        }

        NewsResponse response = executeRequest(url);

        if (response.isError()) {
            handleErrorResponse(response);
        }

        cache.put(url, response);
        return response.getArticles() != null ? response.getArticles() : new ArrayList<>();
    }

    @Override
    public int getTotalResults(NewsQuery query) throws NewsApiException {
        if (query == null) {
            throw new IllegalArgumentException("Query cannot be null");
        }

        String url = buildUrl(query);

        if (cache.containsKey(url)) {
            return cache.get(url).getTotalResults() != null ? cache.get(url).getTotalResults() : 0;
        }

        NewsResponse response = executeRequest(url);

        if (response.isError()) {
            handleErrorResponse(response);
        }

        cache.put(url, response);
        return response.getTotalResults() != null ? response.getTotalResults() : 0;
    }

    private String buildUrl(NewsQuery query) {
        UrlBuilder urlBuilder = UrlBuilder.create()
                .domain(DOMAIN)
                .path(PATH)
                .addQueryParam("q", query.getKeywords())
                .addQueryParam("category", query.getCategory())
                .addQueryParam("country", query.getCountry());

        if (query.getPageSize() != null) {
            urlBuilder.addQueryParam("pageSize", query.getPageSize());
        } else {
            urlBuilder.addQueryParam("pageSize", DEFAULT_PAGE_SIZE);
        }

        if (query.getPage() != null) {
            urlBuilder.addQueryParam("page", query.getPage());
        }

        urlBuilder.addQueryParam("apiKey", apiKey);

        return urlBuilder.build();
    }

    private NewsResponse executeRequest(String url) throws NewsApiException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return gson.fromJson(response.body(), NewsResponse.class);
        } catch (IOException e) {
            throw new NewsApiException("Failed to connect to News API", "connectionError", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NewsApiException("Request was interrupted", "interrupted", e);
        } catch (Exception e) {
            throw new NewsApiException("Failed to parse response", "parseError", e);
        }
    }

    private void handleErrorResponse(NewsResponse response) throws NewsApiException {
        String code = response.getCode();
        String message = response.getMessage();

        if (code == null) {
            throw new NewsApiException(message != null ? message : "Unknown error", "unknown");
        }

        switch (code) {
            case "apiKeyMissing":
                throw new ApiKeyMissingException(message);
            case "apiKeyInvalid":
            case "apiKeyDisabled":
                throw new UnauthorizedException(message);
            case "parameterInvalid":
            case "parametersMissing":
                throw new InvalidParameterException(message);
            case "rateLimited":
            case "maximumResultsReached":
                throw new RateLimitException(message);
            case "serverError":
            case "unexpectedError":
                throw new ServerErrorException(message);
            default:
                throw new NewsApiException(message, code);
        }
    }

    public void clearCache() {
        cache.clear();
    }

    @Override
    public void close() {
        cache.clear();
    }
}

