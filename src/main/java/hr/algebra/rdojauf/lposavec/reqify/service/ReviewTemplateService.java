package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ReviewTemplateDto;
import hr.algebra.rdojauf.lposavec.reqify.model.ReviewTemplate;
import hr.algebra.rdojauf.lposavec.reqify.repository.ReviewTemplateRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReviewTemplateService {
    private final ReviewTemplateRepository repository;

    public ReviewTemplateService(ReviewTemplateRepository repository) {
        this.repository = repository;
    }

    public List<ReviewTemplateDto> getAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public ReviewTemplateDto create(ReviewTemplateDto dto) {
        ReviewTemplate template = new ReviewTemplate();
        apply(template, dto, true);
        return toDto(repository.save(template));
    }

    @Transactional
    public ReviewTemplateDto update(Integer id, ReviewTemplateDto dto) {
        ReviewTemplate template = getTemplate(id);
        if (template.isPublished()) {
            throw new IllegalStateException("Published review templates cannot be edited");
        }
        apply(template, dto, false);
        return toDto(repository.save(template));
    }

    @Transactional
    public ReviewTemplateDto publish(Integer id) {
        ReviewTemplate template = getTemplate(id);
        if (template.getCriteria().isEmpty()) {
            throw new IllegalStateException("A review template must define at least one criterion before publishing");
        }
        template.setPublished(true);
        return toDto(repository.save(template));
    }

    private ReviewTemplate getTemplate(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review template not found: " + id));
    }

    private void apply(ReviewTemplate template, ReviewTemplateDto dto, boolean creating) {
        if (creating && (dto.name() == null || dto.name().isBlank() || dto.type() == null)) {
            throw new IllegalArgumentException("Template name and type are required");
        }
        if (dto.name() != null) {
            template.setName(dto.name());
        }
        if (dto.description() != null) {
            template.setDescription(dto.description());
        }
        if (dto.type() != null) {
            template.setType(hr.algebra.rdojauf.lposavec.reqify.enums.ReviewType.valueOf(dto.type()));
        }
        if (dto.criteria() != null) {
            if (dto.criteria().stream().anyMatch(value -> value == null || value.isBlank())) {
                throw new IllegalArgumentException("Review criteria must not be blank");
            }
            template.setCriteria(List.copyOf(dto.criteria()));
        }
    }

    private ReviewTemplateDto toDto(ReviewTemplate template) {
        return new ReviewTemplateDto(
                template.getId(),
                template.getName(),
                template.getDescription(),
                template.getType().name(),
                List.copyOf(template.getCriteria()),
                template.isPublished());
    }
}
