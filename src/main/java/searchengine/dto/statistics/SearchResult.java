package searchengine.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Value;

import java.util.List;

@Value
@AllArgsConstructor
public class SearchResult {
    private boolean result;
    private int count;
    private List<SearchStatistics> data;

}
