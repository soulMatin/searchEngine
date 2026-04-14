package searchengine.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor
public class TotalStatistics {
    long sites;
    long pages;
    private Long lemmas;
    private boolean indexing;
}
