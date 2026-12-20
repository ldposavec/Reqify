package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ExportDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.ExportRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyDto;
import hr.algebra.rdojauf.lposavec.reqify.model.DataExport;
import hr.algebra.rdojauf.lposavec.reqify.repository.DataExportRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class ExportService {
    private final DataExportRepository repository;
    private final ApplicationService applicationService;
    private final VacancyService vacancyService;
    private final ObjectMapper objectMapper;

    public ExportService(
            DataExportRepository repository,
            ApplicationService applicationService,
            VacancyService vacancyService,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.applicationService = applicationService;
        this.vacancyService = vacancyService;
        this.objectMapper = objectMapper;
    }

    public List<ExportDto> getAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public ExportDto create(ExportRequestDto request) {
        if (request == null || request.resource() == null || request.format() == null) {
            throw new IllegalArgumentException("Export resource and format are required");
        }
        String resource = request.resource().toLowerCase(Locale.ROOT);
        String format = request.format().toLowerCase(Locale.ROOT);
        if (!format.equals("json") && !format.equals("csv")) {
            throw new IllegalArgumentException("Export format must be json or csv");
        }
        byte[] content;
        if (resource.equals("applications")) {
            List<ApplicationDto> applications = applicationService.getAll();
            content = format.equals("json") ? jsonBytes(applications) : applicationsCsv(applications);
        } else if (resource.equals("vacancies")) {
            List<VacancyDto> vacancies = vacancyService.getAll();
            content = format.equals("json") ? jsonBytes(vacancies) : vacanciesCsv(vacancies);
        } else {
            throw new IllegalArgumentException("Unsupported export resource: " + request.resource());
        }
        DataExport export = new DataExport();
        export.setResource(resource);
        export.setFormat(format);
        export.setStatus("COMPLETED");
        export.setContent(content);
        export.setCreatedAt(Instant.now());
        return toDto(repository.save(export));
    }

    public ExportDto getById(Integer id) {
        return toDto(getExport(id));
    }

    public ExportContent download(Integer id) {
        DataExport export = getExport(id);
        String mimeType = export.getFormat().equals("csv") ? "text/csv" : "application/json";
        return new ExportContent(
                export.getResource() + "-" + export.getId() + "." + export.getFormat(),
                mimeType,
                export.getContent().clone());
    }

    private byte[] jsonBytes(Object data) {
        try {
            return objectMapper.writeValueAsBytes(data);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not serialize export data", exception);
        }
    }

    private byte[] applicationsCsv(List<ApplicationDto> applications) {
        StringBuilder csv = new StringBuilder();
        csv.append("id,reference,candidateId,vacancyId,currentStageId,status\r\n");
        for (ApplicationDto application : applications) {
            csv.append(application.id()).append(',')
                    .append(csv(application.reference())).append(',')
                    .append(application.candidateId()).append(',')
                    .append(application.vacancyId()).append(',')
                    .append(application.currentStageId()).append(',')
                    .append(csv(application.status())).append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private byte[] vacanciesCsv(List<VacancyDto> vacancies) {
        StringBuilder csv = new StringBuilder("id,reference,title\r\n");
        for (VacancyDto vacancy : vacancies) {
            csv.append(vacancy.id()).append(',')
                    .append(csv(vacancy.reference())).append(',')
                    .append(csv(vacancy.title())).append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private DataExport getExport(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Export not found: " + id));
    }

    private ExportDto toDto(DataExport export) {
        return new ExportDto(
                export.getId(), export.getResource(), export.getFormat(), export.getStatus(), export.getCreatedAt());
    }

    public record ExportContent(String fileName, String mimeType, byte[] content) {}
}
