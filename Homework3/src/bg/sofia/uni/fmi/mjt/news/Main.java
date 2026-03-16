package bg.sofia.uni.fmi.mjt.news;

import bg.sofia.uni.fmi.mjt.news.client.HttpNewsFeedClient;
import bg.sofia.uni.fmi.mjt.news.model.Article;
import bg.sofia.uni.fmi.mjt.news.query.NewsQuery;

import java.util.List;

public class Main {
    private static final int DEFAULT_PAGE_SIZE = 5;

    public static void main(String[] args) {
        String apiKey = "c72b2c166506498aacbac8aa29bcd297";
        HttpNewsFeedClient client = new HttpNewsFeedClient(apiKey);

        try {
            System.out.println("US Top Headlines \n");

            NewsQuery query = NewsQuery.builder("trump")
                    .country("us")
                    .pageSize(DEFAULT_PAGE_SIZE)
                    .build();

            System.out.println("Query details:");
            System.out.println("  Keywords: " + query.getKeywords());
            System.out.println("  Country: " + query.getCountry());
            System.out.println("  Page Size: " + query.getPageSize());
            System.out.println();

            List<Article> articles = client.getTopHeadlines(query);
            int totalResults = client.getTotalResults(query);

            System.out.println("Total results: " + totalResults);
            System.out.println("Showing: " + articles.size() + " articles\n");

            printArticles(articles);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void printArticles(List<Article> articles) {
        for (int i = 0; i < articles.size(); i++) {
            Article article = articles.get(i);
            System.out.println("[" + (i + 1) + "] " + article.getTitle());
            String sourceName = article.getSource() != null ? article.getSource().getName() : "N/A";
            System.out.println("    Source: " + sourceName);
            String author = article.getAuthor() != null ? article.getAuthor() : "N/A";
            System.out.println("    Author: " + author);
            System.out.println("    URL: " + article.getUrl());
            System.out.println();
        }
    }
}

