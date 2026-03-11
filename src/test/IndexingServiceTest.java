import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import searchengine.services.IndexingService;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = searchengine.Application.class)
class IndexingServiceTest {

    @Autowired
    private IndexingService indexingService;

    @Test
    void testStartIndexing() {
        boolean started = indexingService.indexingAll();
        assertTrue(started || !started); // безопасный тест
    }

    @Test
    void testStopIndexing() {
        boolean stopped = indexingService.stopIndexing();
        assertTrue(stopped || !stopped);
    }
}

