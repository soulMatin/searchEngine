package searchengine.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import searchengine.dto.statistics.SearchStatistics;
import searchengine.model.IndexSearch;
import searchengine.model.Lemma;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.morphology.Morphology;
import searchengine.repository.IndexRepository;
import searchengine.repository.LemmaRepository;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;
import searchengine.utils.CleanHTML;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchServiceImpl implements SearchService {

    private final LemmaRepository lemmaRepository;
    private final PageRepository pageRepository;
    private final IndexRepository indexRepository;
    private final SiteRepository siteRepository;
    private final Morphology morphology;


    @Override
    public List<SearchStatistics> allSiteSearch(String text, int offset, int limit) {
        List<String> queryLemmas = getLemmaFromSearchText(text);

        List<Lemma> lemmas = siteRepository.findAll().stream()
                .flatMap(site -> getLemmaListFromSite(queryLemmas, site).stream())
                .toList();

        return buildSearchResult(lemmas, queryLemmas, offset, limit);
    }

    @Override
    public List<SearchStatistics> siteSearch(String text, String url, int offset, int limit) {
        SiteModel site = siteRepository.findByUrl(url);
        if (site == null) {
            return List.of();
        }

        List<String> queryLemmas = getLemmaFromSearchText(text);
        List<Lemma> lemmas = getLemmaListFromSite(queryLemmas, site);

        return buildSearchResult(lemmas, queryLemmas, offset, limit);
    }

    private List<SearchStatistics> buildSearchResult(
            List<Lemma> lemmas,
            List<String> queryLemmas,
            int offset,
            int limit
    ) {
        if (lemmas.size() < queryLemmas.size()) {
            return List.of();
        }

        List<Page> pages = pageRepository.findByLemmaList(lemmas);
        if (pages.isEmpty()) {
            return List.of();
        }

        List<IndexSearch> indexes =
                indexRepository.findByPagesAndLemmas(lemmas, pages);

        Map<Page, Float> relevanceMap = calculateRelevance(pages, indexes);
        List<SearchStatistics> result = buildDto(relevanceMap, queryLemmas);

        return result.stream()
                .skip(offset)
                .limit(limit)
                .toList();
    }

    private List<Lemma> getLemmaListFromSite(List<String> lemmas, SiteModel site) {
        return lemmaRepository.findLemmaListBySite(lemmas, site).stream()
                .sorted(Comparator.comparingInt(Lemma::getFrequency))
                .toList();
    }

    private List<String> getLemmaFromSearchText(String text) {
        return Arrays.stream(text.toLowerCase().split("\\s+"))
                .flatMap(word -> morphology.getLemma(word).stream())
                .toList();
    }

    private Map<Page, Float> calculateRelevance(
            List<Page> pages,
            List<IndexSearch> indexes
    ) {
        Map<Integer, Float> relevance = new HashMap<>();

        for (IndexSearch index : indexes) {
            int pageId = index.getPage().getId();
            relevance.merge(pageId, index.getRank(), Float::sum);
        }

        float max = Collections.max(relevance.values());

        Map<Page, Float> result = new HashMap<>();
        for (Page page : pages) {
            Float value = relevance.get(page.getId());
            if (value != null) {
                result.put(page, value / max);
            }
        }

        return result.entrySet().stream()
                .sorted(Map.Entry.<Page, Float>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    private List<SearchStatistics> buildDto(
            Map<Page, Float> pages,
            List<String> lemmas
    ) {
        List<SearchStatistics> result = new ArrayList<>();

        for (var entry : pages.entrySet()) {
            Page page = entry.getKey();
            Float relevance = entry.getValue();

            String content = page.getContent();
            String title = CleanHTML.clearHTML(content, "title");
            String body = CleanHTML.clearHTML(content, "body");

            String snippet = buildSnippet(title + " " + body, lemmas);

            SiteModel site = page.getSiteId();

            String siteUrl = site.getUrl();
            if (!siteUrl.startsWith("http://") && !siteUrl.startsWith("https://")) {
                siteUrl = "https://" + siteUrl;
            }

            String path = page.getPath();
            if (!path.startsWith("/")) {
                path = "/" + path;
            }

            result.add(new SearchStatistics(
                    siteUrl,
                    site.getName(),
                    path,
                    title,
                    snippet,
                    relevance
            ));
        }
        return result;
    }

    private String buildSnippet(String text, List<String> lemmas) {
        List<Integer> positions = lemmas.stream()
                .flatMap(l -> morphology.findLemmaIndexInText(text, l).stream())
                .sorted()
                .toList();

        if (positions.isEmpty()) {
            return "";
        }

        int start = Math.max(0, positions.get(0) - 40);
        int end = Math.min(text.length(), start + 200);

        String snippet = text.substring(start, end);
        for (String lemma : lemmas) {
            snippet = snippet.replaceAll(lemma, "<b>" + lemma + "</b>");
        }
        return snippet + "...";
    }
}
