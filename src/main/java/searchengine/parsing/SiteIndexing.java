package searchengine.parsing;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import searchengine.config.Site;
import searchengine.config.SitesList;
import searchengine.dto.statistics.IndexStatics;
import searchengine.dto.statistics.LemmaStatistics;
import searchengine.dto.statistics.PageStatics;
import searchengine.model.*;
import searchengine.repository.IndexRepository;
import searchengine.repository.LemmaRepository;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;

import java.util.Date;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ForkJoinPool;

@RequiredArgsConstructor
@Slf4j
public class SiteIndexing implements Runnable{
    private final String url;
    private final SitesList sitesList;
    private final PageRepository pageRepository;
    private final SiteRepository siteRepository;
    private final LemmaRepository lemmaRepository;
    private final LemmaParser lemmaParser;
    private final IndexDto indexDto;
    private final IndexRepository indexRepository;
    private static final int processorCapabilities = Runtime.getRuntime().availableProcessors();

    private String nameOfSite() {
        return sitesList.getSites().stream()
                .filter(s -> s.getUrl().equals(url))
                .map(Site::getName)
                .findFirst()
                .orElse("");
    }

    @Override
    public void run() {
        try {
            SiteModel siteModel = siteRepository.findByUrl(url);

            if (siteModel != null) {
                siteModel.setSiteEnum(SiteEnum.INDEXING);
                siteModel.setStatusTime(new Date());
                siteRepository.save(siteModel);
                siteRepository.flush();
                siteRepository.delete(siteModel);
            } else {
                siteModel = new SiteModel();
                siteModel.setUrl(url);
                siteModel.setName(nameOfSite());
                siteModel.setSiteEnum(SiteEnum.INDEXING);
                siteModel.setStatusTime(new Date());
                siteRepository.save(siteModel);
            }

            List<PageStatics> pageStaticsList = parsePages(url);
            savePages(siteModel, pageStaticsList);

            lemmaParser.run(siteModel);
            List<LemmaStatistics> lemmaStats = lemmaParser.getLemmaDtoList();
            saveLemmas(siteModel, lemmaStats);

            indexWords(siteModel);

            siteModel.setSiteEnum(SiteEnum.INDEXED);
            siteModel.setStatusTime(new Date());
            siteRepository.save(siteModel);

        } catch (Exception e) {
            log.error("Indexing failed for site: " + url, e);
            SiteModel siteModel = siteRepository.findByUrl(url);
            if (siteModel != null) {
                siteModel.setSiteEnum(SiteEnum.FAILED);
                siteModel.setLastError(e.getMessage());
                siteModel.setStatusTime(new Date());
                siteRepository.save(siteModel);
            }
        }
    }

    private List<PageStatics> parsePages(String url) throws InterruptedException {
        List<PageStatics> pageList = new CopyOnWriteArrayList<>();
        List<String> urlList = new CopyOnWriteArrayList<>();
        ForkJoinPool forkJoinPool = new ForkJoinPool(processorCapabilities);
        pageList = forkJoinPool.invoke(new URLParsing(url + "/", urlList, pageList));
        return pageList;
    }

    private void savePages(SiteModel site, List<PageStatics> pageStaticsList) {
        List<Page> pages = pageStaticsList.stream()
                .map(p -> new Page(site, p.getUrl().replace(site.getUrl(), ""), p.getCode(), p.getContent()))
                .toList();

        pageRepository.flush();
        pageRepository.saveAll(pages);
    }

    private void saveLemmas(SiteModel site, List<LemmaStatistics> lemmaStats) {
        List<Lemma> lemmaList = lemmaStats.stream()
                .map(l -> new Lemma(site, l.getLemma(), l.getFrequency()))
                .toList();

        lemmaRepository.flush();
        lemmaRepository.saveAll(lemmaList);
    }

    private void indexWords(SiteModel site) {
        indexDto.run(site);
        List<IndexStatics> indexStaticsList = new CopyOnWriteArrayList<>(indexDto.getIndex());

        List<IndexSearch> indexList = indexStaticsList.stream()
                .map(i -> new IndexSearch(
                        pageRepository.getById(i.getPageId()),
                        lemmaRepository.getById(i.getLemmaId()),
                        i.getRank()))
                .toList();

        indexRepository.flush();
        indexRepository.saveAll(indexList);
    }
}


