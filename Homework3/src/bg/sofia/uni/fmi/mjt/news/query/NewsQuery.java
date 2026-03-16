package bg.sofia.uni.fmi.mjt.news.query;

import java.util.Objects;

public class NewsQuery {
    private final String keywords;
    private final String category;
    private final String country;
    private final Integer pageSize;
    private final Integer page;

    private NewsQuery(Builder builder) {
        this.keywords = builder.keywords;
        this.category = builder.category;
        this.country = builder.country;
        this.pageSize = builder.pageSize;
        this.page = builder.page;
    }

    public String getKeywords() {
        return keywords;
    }

    public String getCategory() {
        return category;
    }

    public String getCountry() {
        return country;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public Integer getPage() {
        return page;
    }

    public static Builder builder(String keywords) {
        return new Builder(keywords);
    }

    public static class Builder {
        private final String keywords;
        private String category;
        private String country;
        private Integer pageSize;
        private Integer page;

        public Builder(String keywords) {
            if (keywords == null || keywords.trim().isEmpty()) {
                throw new IllegalArgumentException("Keywords cannot be null or empty");
            }
            this.keywords = keywords;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder country(String country) {
            this.country = country;
            return this;
        }

        public Builder pageSize(int pageSize) {
            if (pageSize < 1 || pageSize > 100) {
                throw new IllegalArgumentException("Page size must be between 1 and 100");
            }
            this.pageSize = pageSize;
            return this;
        }

        public Builder page(int page) {
            if (page < 1) {
                throw new IllegalArgumentException("Page must be greater than 0");
            }
            this.page = page;
            return this;
        }

        public NewsQuery build() {
            return new NewsQuery(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NewsQuery newsQuery = (NewsQuery) o;
        return Objects.equals(keywords, newsQuery.keywords) &&
                Objects.equals(category, newsQuery.category) &&
                Objects.equals(country, newsQuery.country) &&
                Objects.equals(pageSize, newsQuery.pageSize) &&
                Objects.equals(page, newsQuery.page);
    }

    @Override
    public int hashCode() {
        return Objects.hash(keywords, category, country, pageSize, page);
    }

    @Override
    public String toString() {
        return "NewsQuery{" +
                "keywords='" + keywords + '\'' +
                ", category='" + category + '\'' +
                ", country='" + country + '\'' +
                ", pageSize=" + pageSize +
                ", page=" + page +
                '}';
    }
}

