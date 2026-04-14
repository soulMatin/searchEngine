package searchengine.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import searchengine.dto.statistics.*;
import searchengine.model.SiteModel;
import searchengine.repository.LemmaRepository;
import searchengine.repository.PageRepository;
import searchengine.repository.SiteRepository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final PageRepository pageRepository;
    private final LemmaRepository lemmaRepository;
    private final SiteRepository siteRepository;
    private TotalStatistics getTotal(){
        Long sites = siteRepository.count();
        Long pages = pageRepository.count();
        Long lemmas = lemmaRepository.count();
        return new TotalStatistics(sites,pages,lemmas,true);
    }

    private DetailedStatisticsItem getDetailed(SiteModel site){
        String url = site.getUrl();
        String name = site.getName();
        String status =  site.getSiteEnum().toString();
        Date statustime = site.getStatusTime();
        String error = site.getLastError();
        long pages = pageRepository.countBySiteId(site);
        long lemmas = lemmaRepository.countBySitePageId(site);
        return  new DetailedStatisticsItem(url,name,status,statustime,error,pages,lemmas);
    }
    private List<DetailedStatisticsItem> getDetailedList(){
        List<SiteModel> siteModels = siteRepository.findAll();
        List<DetailedStatisticsItem> result = new ArrayList<>();
        for (SiteModel site: siteModels){
            DetailedStatisticsItem item = getDetailed(site);
            result.add(item);
        }
        return result;
    }

    @Override
    public StatisticsResponse getStatistics() {
        TotalStatistics total = getTotal();
        List<DetailedStatisticsItem> list = getDetailedList();
        return new StatisticsResponse(true, new StatisticsData(total,list));
    }
}
