package com.example.chatbot.tools;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RssParserTest {

    private static final String SAMPLE = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0"><channel>
              <item>
                <title>India wins the series - The Hindu</title>
                <pubDate>Tue, 01 Dec 2026 06:00:00 GMT</pubDate>
                <source url="https://www.thehindu.com">The Hindu</source>
              </item>
              <item>
                <title>Java 27 released</title>
                <pubDate>Tue, 01 Dec 2026 05:00:00 GMT</pubDate>
              </item>
            </channel></rss>
            """;

    @Test
    void parsesTitleSourceAndDate() throws Exception {
        List<NewsItem> items = RssParser.parse(SAMPLE, 8);

        assertEquals(2, items.size());
        assertEquals("India wins the series", items.get(0).title());
        assertEquals("The Hindu", items.get(0).source());
        assertEquals("unknown source", items.get(1).source());
    }

    @Test
    void respectsTheLimit() throws Exception {
        assertEquals(1, RssParser.parse(SAMPLE, 1).size());
    }
}
