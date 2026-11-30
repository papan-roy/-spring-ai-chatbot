package com.example.chatbot.tools;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

// Turns RSS XML into a list of NewsItem. Plain Java, no Spring.
public final class RssParser {

    private RssParser() {
    }

    public static List<NewsItem> parse(String xml, int limit) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // safe XML parsing: no external entities
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

        Document doc = factory.newDocumentBuilder()
                .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

        NodeList items = doc.getElementsByTagName("item");
        List<NewsItem> result = new ArrayList<>();
        for (int i = 0; i < items.getLength() && result.size() < limit; i++) {
            Element item = (Element) items.item(i);
            String title = text(item, "title");
            String source = text(item, "source");
            String published = text(item, "pubDate");
            // Google News titles end with " - Source": remove it, we show the source separately
            if (!source.isEmpty() && title.endsWith(" - " + source)) {
                title = title.substring(0, title.length() - source.length() - 3);
            }
            result.add(new NewsItem(title, source.isEmpty() ? "unknown source" : source, published));
        }
        return result;
    }

    private static String text(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list.getLength() == 0) {
            return "";
        }
        Node node = list.item(0);
        return node.getTextContent() == null ? "" : node.getTextContent().trim();
    }
}
