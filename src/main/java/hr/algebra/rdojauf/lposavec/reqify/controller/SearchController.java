package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
public class SearchController {
    @GetMapping
    public List<ApiResourceDto> search(@RequestParam(defaultValue = "") String q) {
        return List.of();
    }

    @GetMapping("/suggestions")
    public List<ApiResourceDto> suggestions(@RequestParam(defaultValue = "") String q) {
        return List.of();
    }
}
