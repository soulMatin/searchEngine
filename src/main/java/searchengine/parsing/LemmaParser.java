package searchengine.parsing;

import searchengine.dto.statistics.LemmaStatistics;
import searchengine.model.SiteModel;

import java.util.List;

public interface LemmaParser {
    void run(SiteModel siteModel);
    List<LemmaStatistics> getLemmaDtoList();
}
