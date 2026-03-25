package com.moviereservation.service;

import com.moviereservation.dto.request.CreateReservationRequest;
import com.moviereservation.dto.response.ReservationResponse;
import com.moviereservation.exception.CustomException;
import com.moviereservation.model.*;
import com.moviereservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReservationResponse create(Long userId, CreateReservationRequest req) {
        // Pessimistic lock on showtime to prevent overbooking
        Showtime showtime = showtimeRepository.findByIdWithLock(req.getShowtimeId())
            .orElseThrow(() -> CustomException.notFound("Showtime not found"));

        if (showtime.getStartTime().isBefore(LocalDateTime.now())) {
            throw CustomException.badRequest("Cannot reserve seats for a past showtime");
        }

        // Get currently taken seat IDs
        Set<Long> takenIds = Set.copyOf(
            reservationSeatRepository.findTakenSeatIdsByShowtimeId(req.getShowtimeId())
        );

        // Check all requested seats are valid and available
        List<Seat> seats = seatRepository.findAllById(req.getSeatIds());
        if (seats.size() != req.getSeatIds().size()) {
            throw CustomException.notFound("One or more seats not found");
        }

        // Verify all seats belong to the showtime's theater
        for (Seat seat : seats) {
            if (!seat.getTheater().getId().equals(showtime.getTheater().getId())) {
                throw CustomException.badRequest("Seat " + seat.getRowLabel() + seat.getSeatNumber()
                    + " does not belong to this theater");
            }
            if (takenIds.contains(seat.getId())) {
                throw CustomException.conflict("Seat " + seat.getRowLabel() + seat.getSeatNumber()
                    + " is already reserved");
            }
        }

        User user = userRepository.findById(userId)
            .orElseThrow(() -> CustomException.notFound("User not found"));

        BigDecimal totalPrice = showtime.getPrice()
            .multiply(BigDecimal.valueOf(seats.size()));

        Reservation reservation = Reservation.builder()
            .user(user)
            .showtime(showtime)
            .status(ReservationStatus.CONFIRMED)
            .totalPrice(totalPrice)
            .build();
        reservation = reservationRepository.save(reservation);

        final Reservation savedReservation = reservation;
        List<ReservationSeat> rSeats = seats.stream()
            .map(seat -> ReservationSeat.builder()
                .reservation(savedReservation)
                .seat(seat)
                .build())
            .collect(Collectors.toList());
        reservationSeatRepository.saveAll(rSeats);
        reservation.setReservationSeats(rSeats);

        return ReservationResponse.from(reservation);
    }

    public List<ReservationResponse> getMyReservations(Long userId) {
        return reservationRepository.findByUserId(userId).stream()
            .map(r -> {
                // Load seats
                r.setReservationSeats(reservationSeatRepository
                    .findAll().stream()
                    .filter(rs -> rs.getReservation().getId().equals(r.getId()))
                    .collect(Collectors.toList()));
                return ReservationResponse.from(r);
            })
            .collect(Collectors.toList());
    }

    @Transactional
    public ReservationResponse cancel(Long userId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> CustomException.notFound("Reservation not found"));

        if (!reservation.getUser().getId().equals(userId)) {
            throw CustomException.forbidden("You can only cancel your own reservations");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw CustomException.badRequest("Reservation is already cancelled");
        }
        if (reservation.getShowtime().getStartTime().isBefore(LocalDateTime.now())) {
            throw CustomException.badRequest("Cannot cancel a reservation for a past showtime");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation = reservationRepository.save(reservation);
        reservation.setReservationSeats(reservationSeatRepository
            .findAll().stream()
            .filter(rs -> rs.getReservation().getId().equals(reservation.getId()))
            .collect(Collectors.toList()));
        return ReservationResponse.from(reservation);
    }
}
