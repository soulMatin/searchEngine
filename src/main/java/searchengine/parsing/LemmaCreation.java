package searchengine.parsing;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import searchengine.dto.statistics.LemmaStatistics;
import searchengine.model.Page;
import searchengine.model.SiteModel;
import searchengine.morphology.Morphology;
import searchengine.repository.PageRepository;
import searchengine.utils.CleanHTML;

import java.util.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class LemmaCreation implements LemmaParser {
    private final PageRepository pageRepository;
    private final Morphology morphology;
    private List<LemmaStatistics> lemmaStatisticsList;


    @Override
    public List<LemmaStatistics> getLemmaDtoList() {
        return lemmaStatisticsList;
    }
    
    @Override
    public void run(SiteModel siteModel) {

        lemmaStatisticsList = new ArrayList<>();
        List<Page> pageList = pageRepository.findBySiteId(siteModel);
        Map<String, Integer> lemmaMap = new HashMap<>();

        for (Page page : pageList) {
            String title = CleanHTML.clearHTML(page.getContent(), "title");
            String body = CleanHTML.clearHTML(page.getContent(), "body");
            Map<String, Integer> titleLemmas = morphology.getLemmaHashMap(title);
            Map<String, Integer> bodyLemmas = morphology.getLemmaHashMap(body);

            Set<String> allLemmas = new HashSet<>();
            allLemmas.addAll(titleLemmas.keySet());
            allLemmas.addAll(bodyLemmas.keySet());

            for (String lemma : allLemmas) {
                lemmaMap.put(lemma, lemmaMap.getOrDefault(lemma, 0) + 1);
            }
        }

        lemmaMap.forEach((lemma, freq) -> lemmaStatisticsList.add(new LemmaStatistics(lemma, freq)));
        log.info("Lemma parsing done for site: {}", siteModel.getUrl());
    }
}
