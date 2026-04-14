import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import searchengine.dto.statistics.SearchStatistics;
import searchengine.services.SearchService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = searchengine.Application.class)
class SearchServiceTest {

    @Autowired
    private SearchService searchService;

    @Test
    void testEmptySearchResult() {
        List<SearchStatistics> result =
                searchService.allSiteSearch("несуществующееслово", 0, 10);

        assertNotNull(result);
    }

    @Test
    void testSearchLimit() {
        List<SearchStatistics> result =
                searchService.allSiteSearch("test", 0, 5);

        assertTrue(result.size() <= 5);
    }
}
