package com.example.chatbot.tools;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class NewsTools {

    // Free Google News RSS feeds (India, English). No API key needed.
    private static final String TOP_NEWS_URL =
            "https://news.google.com/rss?hl=en-IN&gl=IN&ceid=IN:en";
    private static final String SEARCH_URL =
            "https://news.google.com/rss/search?q=%s&hl=en-IN&gl=IN&ceid=IN:en";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @Tool(description = "Get today's top news headlines in India")
    public String getTopHeadlines() {
        return fetchHeadlines(TOP_NEWS_URL);
    }

    @Tool(description = "Search the latest news about one topic, for example cricket, Java, stock market")
    public String searchNews(@ToolParam(description = "The topic to search news for") String topic) {
        String encoded = URLEncoder.encode(topic, StandardCharsets.UTF_8);
        return fetchHeadlines(SEARCH_URL.formatted(encoded));
    }

    private String fetchHeadlines(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("User-Agent", "Mozilla/5.0 (SpringAIChatbot)")
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return "The news service answered with HTTP " + response.statusCode() + ".";
            }

            List<NewsItem> items = RssParser.parse(response.body(), 8);
            if (items.isEmpty()) {
                return "No news found.";
            }
            return items.stream().map(NewsItem::toLine).collect(Collectors.joining("\n"));
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Could not fetch the news right now.";
        }
        catch (IOException e) {
            return "Could not fetch the news right now: " + e.getMessage();
        }
        catch (Exception e) {
            return "Could not read the news feed: " + e.getMessage();
        }
    }
}
