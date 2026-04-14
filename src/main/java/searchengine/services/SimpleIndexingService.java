package searchengine.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import searchengine.config.Site;
import searchengine.config.SitesList;
import searchengine.model.SiteEnum;
import searchengine.model.SiteModel;
import searchengine.parsing.IndexDto;
import searchengine.parsing.LemmaParser;
import searchengine.parsing.SiteIndexing;
import searchengine.repository.IndexRepository;
import searchengine.repository.LemmaRepository;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SimpleIndexingService implements IndexingService{
    private static final int processorCapabilities = Runtime.getRuntime().availableProcessors();
    private ExecutorService executorService;
    private final PageRepository pageRepository;
    private final  SiteRepository siteRepository;
    private final SitesList sitesList;
    private final LemmaRepository lemmaRepository;
    private final LemmaParser lemmaParser;
    private final IndexDto indexDto;
    private final IndexRepository indexRepository;


    private boolean checkUrl(String url) {
        List<Site> urlList = sitesList.getSites();
        for (Site site : urlList) {
            if (site.getUrl().equals(url)) {
                return true;
            }
        }
        return false;
    }
    private boolean isIndexingActive() {
        siteRepository.flush();//Сбрасывает все ожидающие изменения в базе данных.
        Iterable<SiteModel> siteList = siteRepository.findAll();
        for (SiteModel site : siteList) {
            if (site.getSiteEnum() == SiteEnum.INDEXING) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean urlIndexing(String url) {
        if (checkUrl(url)) {
            log.info("Start reindexing site - " + url);
            executorService = Executors.newFixedThreadPool(processorCapabilities);
            executorService.submit(new SiteIndexing(url,sitesList,pageRepository,siteRepository,lemmaRepository, lemmaParser,indexDto,indexRepository));
            executorService.shutdown();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean indexingAll() {
        if (isIndexingActive()) {
            log.debug("Indexing already started");
            return false;
        } else {
            List<Site> siteList = sitesList.getSites();
            executorService = Executors.newFixedThreadPool(processorCapabilities);
            for (Site site : siteList) {
                String url = site.getUrl();
                SiteModel sitePage = new SiteModel();
                sitePage.setName(site.getName());
                log.info("Parsing site: " + site.getName());
                executorService.submit(new SiteIndexing(url,sitesList,pageRepository,siteRepository,lemmaRepository, lemmaParser,indexDto,indexRepository));
            }
            executorService.shutdown();
        }
        return true;
    }

    @Override
    public boolean stopIndexing() {
        if (isIndexingActive()) {
            log.info("Indexing was stopped");
            executorService.shutdownNow();
            return true;
        } else {
            log.info("Indexing wasn't stopped because it was not started");
            return false;
        }
    }
}
