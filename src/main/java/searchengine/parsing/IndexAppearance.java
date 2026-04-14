package searchengine.parsing;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import searchengine.dto.statistics.IndexStatics;
import searchengine.model.Lemma;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.morphology.Morphology;
import searchengine.repository.LemmaRepository;
import searchengine.repository.PageRepository;
import searchengine.utils.CleanHTML;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class IndexAppearance implements IndexDto{
    private final PageRepository pageRepository;
    private final LemmaRepository lemmaRepository;
    private final Morphology morphology;
    private List<IndexStatics> indexStaticsList;
    @Override
    public void run(SiteModel siteModel) {
        indexStaticsList = new ArrayList<>();
        List<Page> pages = pageRepository.findBySiteId(siteModel);
        List<Lemma> lemmas = lemmaRepository.findBySitePageId(siteModel);

        for (Page page : pages) {
            if (page.getCode() >= 400) continue;

            String title = CleanHTML.clearHTML(page.getContent(), "title");
            String body = CleanHTML.clearHTML(page.getContent(), "body");

            Map<String, Integer> titleMap = morphology.getLemmaHashMap(title);
            Map<String, Integer> bodyMap = morphology.getLemmaHashMap(body);

            for (Lemma lemma : lemmas) {
                float rank = titleMap.getOrDefault(lemma.getLemma(), 0) + bodyMap.getOrDefault(lemma.getLemma(), 0);
                if (rank > 0) indexStaticsList.add(new IndexStatics(page.getId(), lemma.getId(), rank));
            }
        }
        log.info("Indexing done for site: {}", siteModel.getUrl());

    }

    @Override
    public List<IndexStatics> getIndex() {
        return indexStaticsList;
    }
}
