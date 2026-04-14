import org.junit.jupiter.api.Test;
import searchengine.morphology.LucMorphology;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MorphologyTest {

    private final static LucMorphology morphology = new LucMorphology();

    @Test
    void getLemma_shouldReturnBaseForm() {
        List<String> lemmas = morphology.getLemma("машины");

        assertTrue(lemmas.contains("машина"));
    }

    @Test
    void getLemmaHashMap_shouldCountLemmaFrequency() {
        var map = morphology.getLemmaHashMap("машины машины");

        assertTrue(map.containsKey("машина"));
        assertEquals(2, map.get("машина"));
    }

    @Test
    void findLemmaIndexInText_shouldFindPositions() {
        String text = "Машины стоят на дороге";
        List<Integer> positions = morphology.findLemmaIndexInText(text, "машина");

        assertEquals(1, positions.size());
        assertTrue(positions.get(0) >= 0);
    }
}

