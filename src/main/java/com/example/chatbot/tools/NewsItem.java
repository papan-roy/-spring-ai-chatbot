package com.example.chatbot.tools;

// One headline from the RSS feed.
public record NewsItem(String title, String source, String published) {

    public String toLine() {
        return "- " + title + " (" + source + ", " + published + ")";
    }
}
