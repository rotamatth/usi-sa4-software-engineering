package ch.usi.inf.bsc.sa4.lab02spring.controller;

import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

/**
 * ProxyController handles requests to proxy external URLs. It fetches the content of the given URL,
 * rewrites relative links to absolute links, and returns the modified content with appropriate
 * headers.
 */
@RestController
public class ProxyController {

  /** Logger for logging messages and errors. */
  private static final Logger LOG = LoggerFactory.getLogger(ProxyController.class);

  /** HTTP status code for internal server errors. */
  private static final int HTTP_INTERNAL_SERVER_ERROR = 500;

  /** Regex pattern to match relative href links in HTML content. */
  private static final Pattern HREF_PATTERN = Pattern.compile("(?<=href=\")(/[^\"#]*)");

  /** Regex pattern to match relative src links in HTML content. */
  private static final Pattern SRC_PATTERN = Pattern.compile("(?<=src=\")(/[^\"#]*)");

  /**
   * Proxies the content of the given URL, rewrites relative links to absolute links, and returns
   * the modified content with appropriate headers.
   *
   * @param url the URL to fetch and proxy
   * @return a ResponseEntity containing the modified content or an error message
   */
  @GetMapping("/proxy")
  public ResponseEntity<String> proxy(@RequestParam String url) {
    try {
      final RestTemplate restTemplate = new RestTemplate();
      String content = restTemplate.getForObject(url, String.class);

      // Rewrite relative links to absolute links
      final String baseUrl = url.substring(0, url.lastIndexOf('/') + 1);
      content = HREF_PATTERN.matcher(content).replaceAll(baseUrl + "$1");
      content = SRC_PATTERN.matcher(content).replaceAll(baseUrl + "$1");

      // Remove <base> tags
      content = content.replaceAll("(?i)<base[^>]*>", "");

      final HttpHeaders headers = new HttpHeaders();
      headers.add("Content-Type", "text/html; charset=UTF-8");
      headers.add("Access-Control-Allow-Origin", "*");
      headers.add("Access-Control-Allow-Methods", "GET, OPTIONS");
      headers.add("Access-Control-Allow-Headers", "Content-Type");
      headers.add("X-Frame-Options", "");
      headers.add("Content-Security-Policy", "frame-ancestors *");

      return ResponseEntity.ok().headers(headers).body(content);
    } catch (Exception e) {
      // Log the exception
      LOG.error("Failed to fetch the requested URL: {}", url, e);
      return ResponseEntity.status(HTTP_INTERNAL_SERVER_ERROR)
          .body("Failed to fetch the requested URL");
    }
  }
}
