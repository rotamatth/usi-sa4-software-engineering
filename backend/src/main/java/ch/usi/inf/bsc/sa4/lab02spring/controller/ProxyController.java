package ch.usi.inf.bsc.sa4.lab02spring.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class ProxyController {

    @GetMapping("/proxy")
    public ResponseEntity<String> proxy(@RequestParam String url) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String content = restTemplate.getForObject(url, String.class);

            // Rewrite relative links to absolute links
            String baseUrl = url.substring(0, url.lastIndexOf("/") + 1);
            content = content.replaceAll("(?<=href=\")(/[^\"#]*)", baseUrl + "$1");
            content = content.replaceAll("(?<=src=\")(/[^\"#]*)", baseUrl + "$1");

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Type", "text/html");
            headers.add("X-Frame-Options", ""); // Remove X-Frame-Options
            headers.add("Content-Security-Policy", "frame-ancestors *");

            return ResponseEntity.ok().headers(headers).body(content);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to fetch the requested URL");
        }
    }
}