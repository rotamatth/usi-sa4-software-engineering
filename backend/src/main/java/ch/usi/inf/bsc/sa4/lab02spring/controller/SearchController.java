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

/**
 * Search Controller Class
 *
 * <p>This controller handles HTTP requests related to search functionality. It provides a REST API
 * endpoint that allows users to search for topics, exercises, and materials using keywords.
 *
 * <p>Main features: - Provides keyword-based search functionality - Returns search results in a DTO
 * object
 *
 * @author System Development Team
 * @version 1.0
 */
@RestController
@RequestMapping("/search")
@Tag(
    name = "Search Controller",
    description = "Endpoints for retrieving data based on keywords searched by user.")
public class SearchController {

  /**
   * Service responsible for handling search operations. This service is used to perform
   * keyword-based searches across topics, exercises, and materials in the system.
   */
  private final SearchService searchService;

  /**
   * Constructs a new SearchController with the specified search service. This constructor is used
   * for dependency injection of the search service that will handle all search-related operations.
   *
   * @param searchService the service responsible for handling search operations
   * @throws IllegalArgumentException if searchService is null
   */
  @Autowired
  public SearchController(SearchService searchService) {
    this.searchService = searchService;
  }

  /**
   * Searches for items across topics, exercises, and materials using the provided keyword. This
   * endpoint performs a case-insensitive search and returns all matching items in a structured DTO
   * format.
   *
   * @param keyword the search term to look for in item names and descriptions
   * @return SearchResultDTO containing all matching topics, exercises, and materials
   * @throws IllegalArgumentException if keyword is null or empty
   */
  @GetMapping("/{keyword}")
  @Operation(
      summary = "Search items by keyword",
      description =
          "Returns all topics, exercises, and materials containing the keyword in their name or description.")
  public SearchResultDTO searchByKeyword(@PathVariable String keyword) {
    return searchService.searchByKeyword(keyword);
  }
}
