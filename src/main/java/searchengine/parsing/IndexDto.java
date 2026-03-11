package searchengine.parsing;

import searchengine.dto.statistics.IndexStatics;
import searchengine.model.SiteModel;

import java.util.List;

public interface IndexDto {
    void run(SiteModel siteModel);
    List<IndexStatics> getIndex();
}
