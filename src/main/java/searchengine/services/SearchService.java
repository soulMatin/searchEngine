package searchengine.services;

import searchengine.dto.statistics.SearchStatistics;

import java.util.List;

public interface SearchService {
    List<SearchStatistics> allSiteSearch(String text, int offset, int limit);
    List<SearchStatistics> siteSearch(String searchText,String url,int offset,int limit);
}
