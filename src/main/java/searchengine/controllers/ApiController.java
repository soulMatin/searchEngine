package searchengine.controllers;


import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import searchengine.dto.statistics.*;
import searchengine.repository.SiteRepository;
import searchengine.services.IndexingService;
import searchengine.services.SearchService;
import searchengine.services.StatisticsService;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@Tag(name = "")
public class ApiController {

    private final StatisticsService statisticsService;

    private final IndexingService indexingService;
    private final SiteRepository siteRepository;
    private final SearchService searchService;

    public ApiController(StatisticsService statisticsService, IndexingService indexingService, SiteRepository siteRepository,SearchService searchService) {
        this.statisticsService = statisticsService;
        this.indexingService = indexingService;
        this.siteRepository = siteRepository;
        this.searchService = searchService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> statistics() {
        return ResponseEntity.ok(statisticsService.getStatistics());
    }

    @GetMapping("/startIndexing")
    public ResponseEntity<Object> startIndexing() {
        if (indexingService.indexingAll()) {
            return new ResponseEntity<>(new Response(true), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(new BadRequest(false, "Indexing not started"),
                    HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/stopIndexing")
    public ResponseEntity<Object> stopIndexing() {
        if (indexingService.stopIndexing()) {
            return new ResponseEntity<>(new Response(true), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(new BadRequest(false, "Indexing was not stopped because it was not started"), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/indexPage")
    public ResponseEntity<Object> indexPage(@RequestParam(name = "url") String url){
        if (url.isBlank()){
            log.info("URL is empty");
            return new ResponseEntity<>(new BadRequest(false,"URL is empty"),HttpStatus.BAD_REQUEST);
        } else if (indexingService.urlIndexing(url)){
            log.info("Page - " + url + " - reindexing");
            return new ResponseEntity<>(new Response(true),HttpStatus.OK);
        } else {
            log.info("Page out of configuration file");
            return new ResponseEntity<>(new BadRequest(false, "Page out of configuration file"),HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<Object> search(@RequestParam(name = "query", required = false, defaultValue = "") String request,
                                         @RequestParam(name = "site",required = false, defaultValue = "") String site,
                                         @RequestParam(name = "offset", required = false, defaultValue = "0") int offset,
                                         @RequestParam(name = "limit",required = false, defaultValue = "20") int limit){
        if (request.isEmpty()){
            return new ResponseEntity<>(new BadRequest(false,"Empty request"), HttpStatus.BAD_REQUEST);
        } else {
            List<SearchStatistics> searchData;
            if (!site.isEmpty()){
                if (siteRepository.findByUrl(site) == null){
                    return new ResponseEntity<>(new BadRequest(false, "Page not found"), HttpStatus.BAD_REQUEST);
                } else {
                    searchData = searchService.siteSearch(request,site,offset,limit);
                }
            } else {
                searchData = searchService.allSiteSearch(request,offset,limit);
            }
            return new ResponseEntity<>(new SearchResult(true,searchData.size(),searchData),HttpStatus.OK);
        }
    }
}
