package hr.algebra.rdojauf.lposavec.reqify.controller;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reference-data")
public class ReferenceDataController {
    @GetMapping("/countries")
    public List<String> countries() {
        return List.of();
    }

    @GetMapping("/languages")
    public List<String> languages() {
        return List.of();
    }

    @GetMapping("/document-types")
    public List<String> documentTypes() {
        return List.of();
    }

    @GetMapping("/vacancy-statuses")
    public List<String> vacancyStatuses() {
        return List.of();
    }
}
