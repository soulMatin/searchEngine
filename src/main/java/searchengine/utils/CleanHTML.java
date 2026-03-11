package searchengine.utils;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

public class CleanHTML {
    public static String clearHTML(String content, String selector) {
        StringBuilder html = new StringBuilder();
        var doc = Jsoup.parse(content);
        var elements = doc.select(selector);
        for (Element e : elements) {
            html.append(e.html());
        }
        return Jsoup.parse(html.toString()).text();
    }
}
