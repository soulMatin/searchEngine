package searchengine.morphology;

import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.morphology.russian.RussianLuceneMorphology;
import org.springframework.stereotype.Component;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


@Component
@Slf4j
public class LucMorphology implements Morphology{

    private final static RussianLuceneMorphology russianLuceneMorphology;

    static {
        try {russianLuceneMorphology = new RussianLuceneMorphology();}
        catch (Exception e) {throw new RuntimeException(e);}
    }



    @Override
    public List<String> getLemma(String word) {
        try {
            if (!morphInfo(word)) return russianLuceneMorphology.getNormalForms(word);
        } catch (Exception e) { log.debug("Symbol not found: " + word); }
        return new ArrayList<>();
    }


    public static boolean morphInfo(String word){
        return russianLuceneMorphology.getMorphInfo(word).stream().anyMatch(w ->
                w.contains("ПРЕДЛ") || w.contains("ЧАСТ") || w.contains("СОЮЗ") || w.contains("МЕЖД") || w.length() <= 3
        );
    }

    @Override
    public HashMap<String, Integer> getLemmaHashMap(String content) {
        HashMap<String, Integer> map = new HashMap<>();
        String[] words = content.toLowerCase().replaceAll("[\\p{Punct}0-9№©◄«»—@…-]", " ").split("\\s+");
        for (String w : words) getLemma(w).forEach(lemma -> map.put(lemma, map.getOrDefault(lemma, 0) + 1));
        return map;
    }


    @Override
    public List<Integer> findLemmaIndexInText(String content, String lemma) {
        List<Integer> indices = new ArrayList<>();
        int pos = 0;
        for (String word : content.toLowerCase().replaceAll("[\\p{Punct}0-9№©◄«»—@…-]", " ").split("\\s+")) {
            if (getLemma(word).contains(lemma)) indices.add(pos);
            pos += word.length() + 1;
        }
        return indices;
    }

}
