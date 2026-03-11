package searchengine.parsing;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import searchengine.dto.statistics.PageStatics;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.RecursiveTask;

@Slf4j
public class URLParsing extends RecursiveTask<List<PageStatics>> {
    private final String address;
    private final List<String> visited;
    private final List<PageStatics> pages;

    public URLParsing(String address, List<String> visited, List<PageStatics> pages) {
        this.address = address;
        this.visited = visited;
        this.pages = pages;
    }

    public Document connect(String url) {
        try {
            Thread.sleep(150);
            return  Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows; U; WindowsNT 5.1; en-US; rv1.8.1.6) Gecko/20070725 Firefox/2.0.0.6")
                    .referrer("http://www.google.com")
                    .get();
        } catch (Exception e) {
            log.debug("Connection failed: {}", url);
            return null;
        }

    }

    @Override
    protected List<PageStatics> compute() {
        try {
            Thread.sleep(200);
            Document doc = connect(address);
            if (doc == null) return pages;

            pages.add(new PageStatics(doc.outerHtml(), address, doc.connection().response().statusCode()));
            Elements links = doc.select("a[href]");
            List<URLParsing> tasks = new ArrayList<>();

            for (Element link : links) {
                String href = link.absUrl("href");
                if (!visited.contains(href) && href.startsWith(address) && !href.contains("#") && !href.matches(".*(\\.pdf|\\.jpg|\\.png)$")) {
                    visited.add(href);
                    URLParsing task = new URLParsing(href, visited, pages);
                    task.fork();
                    tasks.add(task);
                }
            }
            tasks.forEach(ForkJoinTask::join);
        } catch (InterruptedException e) {
            log.warn("Parsing interrupted for: {}", address);
        }
        return pages;

    }
}
