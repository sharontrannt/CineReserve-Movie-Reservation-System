package com.moviereservation.service;

import com.moviereservation.dto.request.CreateTheaterRequest;
import com.moviereservation.dto.response.TheaterResponse;
import com.moviereservation.exception.CustomException;
import com.moviereservation.model.*;
import com.moviereservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TheaterService {

    private final TheaterRepository theaterRepository;
    private final SeatRepository seatRepository;

    public List<TheaterResponse> getAll() {
        return theaterRepository.findAll().stream()
            .map(TheaterResponse::from).collect(Collectors.toList());
    }

    public TheaterResponse getById(Long id) {
        return TheaterResponse.from(findById(id));
    }

    @Transactional
    public TheaterResponse create(CreateTheaterRequest req) {
        Theater theater = Theater.builder()
            .name(req.getName())
            .totalRows(req.getTotalRows())
            .seatsPerRow(req.getSeatsPerRow())
            .build();
        theater = theaterRepository.save(theater);

        List<Seat> seats = new ArrayList<>();
        for (int row = 0; row < req.getTotalRows(); row++) {
            String rowLabel = String.valueOf((char) ('A' + row));
            for (int num = 1; num <= req.getSeatsPerRow(); num++) {
                seats.add(Seat.builder()
                    .theater(theater)
                    .rowLabel(rowLabel)
                    .seatNumber(num)
                    .build());
            }
        }
        seatRepository.saveAll(seats);
        return TheaterResponse.from(theater);
    }

    public void delete(Long id) {
        findById(id);
        theaterRepository.deleteById(id);
    }

    private Theater findById(Long id) {
        return theaterRepository.findById(id)
            .orElseThrow(() -> CustomException.notFound("Theater not found with id: " + id));
    }
}
