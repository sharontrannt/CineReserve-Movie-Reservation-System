package com.moviereservation.service;

import com.moviereservation.dto.request.CreateMovieRequest;
import com.moviereservation.dto.response.MovieResponse;
import com.moviereservation.exception.CustomException;
import com.moviereservation.model.Movie;
import com.moviereservation.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
            .map(MovieResponse::from).collect(Collectors.toList());
    }

    public MovieResponse getById(Long id) {
        return MovieResponse.from(findById(id));
    }

    public MovieResponse create(CreateMovieRequest req) {
        Movie movie = Movie.builder()
            .title(req.getTitle())
            .description(req.getDescription())
            .posterUrl(req.getPosterUrl())
            .genre(req.getGenre())
            .durationMinutes(req.getDurationMinutes())
            .build();
        return MovieResponse.from(movieRepository.save(movie));
    }

    public MovieResponse update(Long id, CreateMovieRequest req) {
        Movie movie = findById(id);
        movie.setTitle(req.getTitle());
        movie.setDescription(req.getDescription());
        movie.setPosterUrl(req.getPosterUrl());
        movie.setGenre(req.getGenre());
        movie.setDurationMinutes(req.getDurationMinutes());
        return MovieResponse.from(movieRepository.save(movie));
    }

    public void delete(Long id) {
        findById(id);
        movieRepository.deleteById(id);
    }

    private Movie findById(Long id) {
        return movieRepository.findById(id)
            .orElseThrow(() -> CustomException.notFound("Movie not found with id: " + id));
    }
}
