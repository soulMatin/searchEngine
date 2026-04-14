package searchengine.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor
public class LemmaStatistics {
    String lemma;
    int frequency;
}
