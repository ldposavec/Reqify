package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/v1/extractions")
public class ExtractionCallbackController {
    @PostMapping("/{jobId}/completed")
    public ApiResourceDto completed(@PathVariable Integer jobId, @RequestBody ApiResourceDto payload) {
        return new ApiResourceDto(jobId, "Extraction completed");
    }

    @PostMapping("/{jobId}/failed")
    public ApiResourceDto failed(@PathVariable Integer jobId, @RequestBody ApiResourceDto payload) {
        return new ApiResourceDto(jobId, "Extraction failed");
    }
}
