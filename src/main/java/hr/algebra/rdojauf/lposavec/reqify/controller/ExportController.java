package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/exports")
public class ExportController {
    @PostMapping
    public ApiResourceDto create(@RequestBody ApiResourceDto body) {
        return new ApiResourceDto(null, "Export");
    }

    @GetMapping
    public java.util.List<ApiResourceDto> all() {
        return java.util.List.of();
    }

    @GetMapping("/{exportId}/status")
    public ApiResourceDto status(@PathVariable Integer exportId) {
        return new ApiResourceDto(exportId, "Export status");
    }

    @GetMapping("/{exportId}/download")
    public ApiResourceDto download(@PathVariable Integer exportId) {
        return new ApiResourceDto(exportId, "Export download");
    }
}
