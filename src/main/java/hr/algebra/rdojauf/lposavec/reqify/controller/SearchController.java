package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.SearchResultDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.SearchSuggestionDto;
import hr.algebra.rdojauf.lposavec.reqify.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
public class SearchController {
    private final SearchService service;

    public SearchController(SearchService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<SearchResultDto>> search(@RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(service.search(q));
    }

    @GetMapping("/suggestions")
    public ResponseEntity<List<SearchSuggestionDto>> suggestions(
            @RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(service.suggestions(q));
    }
}
