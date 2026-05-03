package chsu.example.sports_medicine.service;

import chsu.example.sports_medicine.model.Review;
import chsu.example.sports_medicine.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public List<Review> findAll() {
        return reviewRepository.findAll();
    }

    public List<Review> findAll(String filterText) {
        if (filterText == null || filterText.isEmpty()) {
            return reviewRepository.findAll();
        }
        return reviewRepository.search(filterText);
    }

    public void save(Review review) {
        reviewRepository.save(review);
    }

    public void delete(Review review) {
        reviewRepository.delete(review);
    }
}