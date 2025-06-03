package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.SearchResultDTO;
import ch.usi.inf.bsc.sa4.lab02spring.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/search")
@Tag(
    name = "Search Controller",
    description = "Endpoints for retrieving data based on keywords searched by user.")
public class SearchController {

  private final SearchService searchService;

  @Autowired
  public SearchController(SearchService searchService) {
    this.searchService = searchService;
  }

  @GetMapping("/{keyword}")
  @Operation(
      summary = "Search items by keyword",
      description =
          "Returns all topics, exercises, and materials containing the keyword in their name or description.")
  public SearchResultDTO searchByKeyword(@PathVariable String keyword) {
    return searchService.searchByKeyword(keyword);
  }
}
