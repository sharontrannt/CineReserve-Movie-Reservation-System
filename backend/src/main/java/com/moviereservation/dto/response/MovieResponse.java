package com.moviereservation.dto.response;

import com.moviereservation.model.Movie;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MovieResponse {
    private Long id;
    private String title;
    private String description;
    private String posterUrl;
    private String genre;
    private Integer durationMinutes;
    private LocalDateTime createdAt;

    public static MovieResponse from(Movie m) {
        MovieResponse r = new MovieResponse();
        r.setId(m.getId());
        r.setTitle(m.getTitle());
        r.setDescription(m.getDescription());
        r.setPosterUrl(m.getPosterUrl());
        r.setGenre(m.getGenre());
        r.setDurationMinutes(m.getDurationMinutes());
        r.setCreatedAt(m.getCreatedAt());
        return r;
    }
}
