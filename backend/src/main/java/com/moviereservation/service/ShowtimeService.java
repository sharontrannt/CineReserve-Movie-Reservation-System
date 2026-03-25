package com.moviereservation.service;

import com.moviereservation.dto.request.CreateShowtimeRequest;
import com.moviereservation.dto.response.*;
import com.moviereservation.exception.CustomException;
import com.moviereservation.model.*;
import com.moviereservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final SeatRepository seatRepository;
    private final ReservationSeatRepository reservationSeatRepository;

    public List<ShowtimeResponse> getByDate(LocalDate date, Long movieId) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        List<Showtime> list;
        if (movieId != null) {
            list = showtimeRepository.findByMovieAndDate(movieId, start, end);
        } else {
            list = showtimeRepository.findByDate(start, end);
        }
        return list.stream().map(s -> {
            ShowtimeResponse r = ShowtimeResponse.from(s);
            long taken = reservationSeatRepository.findTakenSeatIdsByShowtimeId(s.getId()).size();
            r.setAvailableSeats((long)(s.getTheater().getTotalRows() * s.getTheater().getSeatsPerRow()) - taken);
            return r;
        }).collect(Collectors.toList());
    }

    public ShowtimeResponse getById(Long id) {
        Showtime s = findById(id);
        ShowtimeResponse r = ShowtimeResponse.from(s);
        long taken = reservationSeatRepository.findTakenSeatIdsByShowtimeId(id).size();
        r.setAvailableSeats((long)(s.getTheater().getTotalRows() * s.getTheater().getSeatsPerRow()) - taken);
        return r;
    }

    public List<SeatResponse> getSeatsForShowtime(Long showtimeId) {
        Showtime showtime = findById(showtimeId);
        List<Seat> seats = seatRepository.findByTheaterId(showtime.getTheater().getId());
        Set<Long> takenIds = Set.copyOf(reservationSeatRepository.findTakenSeatIdsByShowtimeId(showtimeId));
        return seats.stream()
            .sorted((a, b) -> {
                int rc = a.getRowLabel().compareTo(b.getRowLabel());
                return rc != 0 ? rc : a.getSeatNumber().compareTo(b.getSeatNumber());
            })
            .map(seat -> SeatResponse.from(seat, takenIds.contains(seat.getId())))
            .collect(Collectors.toList());
    }

    public List<ShowtimeResponse> getByMovieId(Long movieId) {
        return showtimeRepository.findByMovieId(movieId).stream()
            .map(s -> {
                ShowtimeResponse r = ShowtimeResponse.from(s);
                long taken = reservationSeatRepository.findTakenSeatIdsByShowtimeId(s.getId()).size();
                r.setAvailableSeats((long)(s.getTheater().getTotalRows() * s.getTheater().getSeatsPerRow()) - taken);
                return r;
            }).collect(Collectors.toList());
            
    }

    public ShowtimeResponse create(CreateShowtimeRequest req) {
        Movie movie = movieRepository.findById(req.getMovieId())
            .orElseThrow(() -> CustomException.notFound("Movie not found"));
        Theater theater = theaterRepository.findById(req.getTheaterId())
            .orElseThrow(() -> CustomException.notFound("Theater not found"));
        if (req.getEndTime().isBefore(req.getStartTime())) {
            throw CustomException.badRequest("End time must be after start time");
        }
        Showtime showtime = Showtime.builder()
            .movie(movie)
            .theater(theater)
            .startTime(req.getStartTime())
            .endTime(req.getEndTime())
            .price(req.getPrice())
            .build();
        return ShowtimeResponse.from(showtimeRepository.save(showtime));
    }

    public ShowtimeResponse update(Long id, CreateShowtimeRequest req) {
        Showtime showtime = findById(id);
        Movie movie = movieRepository.findById(req.getMovieId())
            .orElseThrow(() -> CustomException.notFound("Movie not found"));
        Theater theater = theaterRepository.findById(req.getTheaterId())
            .orElseThrow(() -> CustomException.notFound("Theater not found"));
        showtime.setMovie(movie);
        showtime.setTheater(theater);
        showtime.setStartTime(req.getStartTime());
        showtime.setEndTime(req.getEndTime());
        showtime.setPrice(req.getPrice());
        return ShowtimeResponse.from(showtimeRepository.save(showtime));
    }

    public void delete(Long id) {
        findById(id);
        showtimeRepository.deleteById(id);
    }

    private Showtime findById(Long id) {
        return showtimeRepository.findById(id)
            .orElseThrow(() -> CustomException.notFound("Showtime not found with id: " + id));
    }
}
