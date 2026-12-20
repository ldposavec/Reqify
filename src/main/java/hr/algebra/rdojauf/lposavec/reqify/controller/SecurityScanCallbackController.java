package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApiResourceDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/v1/security-scans")
public class SecurityScanCallbackController {
    @PostMapping("/{scanId}/result")
    public ApiResourceDto receive(@PathVariable Integer scanId, @RequestBody ApiResourceDto payload) {
        return new ApiResourceDto(scanId, "Security scan result received");
    }
}
