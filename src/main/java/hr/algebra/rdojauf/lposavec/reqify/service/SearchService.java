package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ApplicationDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.CandidateDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.SearchResultDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.SearchSuggestionDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.VacancyDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class SearchService {
    private final ApplicationService applicationService;
    private final CandidateService candidateService;
    private final VacancyService vacancyService;

    public SearchService(
            ApplicationService applicationService,
            CandidateService candidateService,
            VacancyService vacancyService) {
        this.applicationService = applicationService;
        this.candidateService = candidateService;
        this.vacancyService = vacancyService;
    }

    public List<SearchResultDto> search(String query) {
        String term = normalize(query);
        if (term.isEmpty()) {
            return List.of();
        }
        List<SearchResultDto> results = new ArrayList<>();
        for (ApplicationDto application : applicationService.getAll()) {
            if (contains(application.reference(), term)) {
                results.add(new SearchResultDto("application", application.id(), application.reference()));
            }
        }
        for (VacancyDto vacancy : vacancyService.getAll()) {
            if (contains(vacancy.title(), term) || contains(vacancy.reference(), term)) {
                results.add(new SearchResultDto("vacancy", vacancy.id(), vacancy.title()));
            }
        }
        for (CandidateDto candidate : candidateService.getAll()) {
            if (contains(candidate.getAnonymousReference(), term)
                    || contains(candidate.getProfessionalSummary(), term)) {
                results.add(new SearchResultDto(
                        "candidate",
                        candidate.getId(),
                        candidate.getAnonymousReference() == null
                                ? "Candidate " + candidate.getId()
                                : candidate.getAnonymousReference()));
            }
        }
        return List.copyOf(results);
    }

    public List<SearchSuggestionDto> suggestions(String query) {
        return search(query).stream()
                .map(result -> new SearchSuggestionDto(result.type(), result.label()))
                .distinct()
                .limit(10)
                .toList();
    }

    private boolean contains(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term);
    }

    private String normalize(String query) {
        return query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    }
}
