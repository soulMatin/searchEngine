import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import searchengine.dto.statistics.StatisticsResponse;
import searchengine.dto.statistics.TotalStatistics;
import searchengine.services.StatisticsService;


import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest(classes = searchengine.Application.class)
class StatisticsServiceTest {

    @Autowired
    private StatisticsService statisticsService;

    @Test
    void testGetStatisticsNotNull() {
        StatisticsResponse response = statisticsService.getStatistics();

        assertNotNull(response);
        assertTrue(response.isResult());
        assertNotNull(response.getStatistics());
    }

    @Test
    void testStatisticsFields() {
        StatisticsResponse response = statisticsService.getStatistics();

        TotalStatistics total = response.getStatistics().getTotal();
        assertNotNull(total);
        assertTrue(total.isIndexing());
    }
}

