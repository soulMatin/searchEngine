import org.junit.jupiter.api.Test;
import searchengine.utils.CleanHTML;

import static org.junit.jupiter.api.Assertions.*;

class CleanHTMLTest {

    @Test
    void clearHTML_shouldRemoveTags() {
        String html = "<html><body><h1>Hello</h1></body></html>";

        String result = CleanHTML.clearHTML(html, "body");

        assertEquals("Hello", result);
    }

    @Test
    void clearHTML_shouldExtractTitle() {
        String html = "<title>Page title</title>";

        String result = CleanHTML.clearHTML(html, "title");

        assertEquals("Page title", result);
    }
}
