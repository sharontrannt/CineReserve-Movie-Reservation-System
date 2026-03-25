package com.moviereservation.dto.response;

import com.moviereservation.model.Showtime;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShowtimeResponse {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private String movieGenre;
    private String moviePosterUrl;
    private Integer movieDuration;
    private Long theaterId;
    private String theaterName;
    private Integer theaterTotalSeats;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal price;
    private Long availableSeats;

    public static ShowtimeResponse from(Showtime s) {
        ShowtimeResponse r = new ShowtimeResponse();
        r.setId(s.getId());
        r.setMovieId(s.getMovie().getId());
        r.setMovieTitle(s.getMovie().getTitle());
        r.setMovieGenre(s.getMovie().getGenre());
        r.setMoviePosterUrl(s.getMovie().getPosterUrl());
        r.setMovieDuration(s.getMovie().getDurationMinutes());
        r.setTheaterId(s.getTheater().getId());
        r.setTheaterName(s.getTheater().getName());
        r.setTheaterTotalSeats(s.getTheater().getTotalRows() * s.getTheater().getSeatsPerRow());
        r.setStartTime(s.getStartTime());
        r.setEndTime(s.getEndTime());
        r.setPrice(s.getPrice());
        return r;
    }
}
