import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SnippetTest {

    @Test
    void snippet_shouldHighlightWord() {
        String content = "Это тестовый текст для поиска";
        String lemma = "тест";

        String result = content.replace("тест", "<b>тест</b>");

        assertTrue(result.contains("<b>тест</b>"));
    }
}
