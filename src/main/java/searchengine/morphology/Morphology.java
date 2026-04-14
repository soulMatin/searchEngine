package searchengine.morphology;

import java.util.HashMap;
import java.util.List;

public interface Morphology {
    List<String> getLemma(String word);
    HashMap<String, Integer> getLemmaHashMap(String subjectMatter);
    List<Integer> findLemmaIndexInText(String subjectMatter, String lemma);
}
