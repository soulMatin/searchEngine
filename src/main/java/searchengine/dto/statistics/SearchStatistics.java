package searchengine.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor
public class SearchStatistics {
    private String adress;
    private String siteName;
    private String url;
    private String title;
    private String snippet;
    private float relevance;

    public String getUrl() {
        return adress + url;
    }
}
