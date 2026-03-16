package bg.sofia.uni.fmi.mjt.news.client;

import bg.sofia.uni.fmi.mjt.news.exception.NewsApiException;
import bg.sofia.uni.fmi.mjt.news.model.Article;
import bg.sofia.uni.fmi.mjt.news.query.NewsQuery;

import java.util.List;

public interface NewsFeedClient extends AutoCloseable {

    List<Article> getTopHeadlines(NewsQuery query) throws NewsApiException;

    int getTotalResults(NewsQuery query) throws NewsApiException;

    @Override
    void close();
}

