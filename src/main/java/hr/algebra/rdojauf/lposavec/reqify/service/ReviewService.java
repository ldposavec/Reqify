package hr.algebra.rdojauf.lposavec.reqify.service;

import hr.algebra.rdojauf.lposavec.reqify.dto.ReviewDto;

import java.util.List;

public interface ReviewService {
    List<ReviewDto> getAll();
    ReviewDto getById(Integer id);
    ReviewDto save(ReviewDto dto);
    ReviewDto update(Integer id, ReviewDto dto);
    void deleteById(Integer id);
}
