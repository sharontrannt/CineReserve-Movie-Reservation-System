package com.moviereservation.service;

import com.moviereservation.dto.response.*;
import com.moviereservation.exception.CustomException;
import com.moviereservation.model.*;
import com.moviereservation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final UserRepository userRepository;

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAllWithDetails().stream()
            .map(r -> {
                r.setReservationSeats(reservationSeatRepository.findAll().stream()
                    .filter(rs -> rs.getReservation().getId().equals(r.getId()))
                    .collect(Collectors.toList()));
                return ReservationResponse.from(r);
            }).collect(Collectors.toList());
    }

    public AdminReportResponse getReport() {
        long total = reservationRepository.count();
        long confirmed = reservationRepository.findAll().stream()
            .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED).count();
        long cancelled = total - confirmed;

        BigDecimal revenue = reservationRepository.sumRevenueByDateRange(
            LocalDateTime.of(2000, 1, 1, 0, 0),
            LocalDateTime.now().plusYears(10)
        );
        if (revenue == null) revenue = BigDecimal.ZERO;

        return AdminReportResponse.builder()
            .totalReservations(total)
            .confirmedReservations(confirmed)
            .cancelledReservations(cancelled)
            .totalRevenue(revenue)
            .totalMovies(movieRepository.count())
            .totalTheaters(theaterRepository.count())
            .totalUsers(userRepository.count())
            .build();
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
            .map(UserResponse::from).collect(Collectors.toList());
    }

    public UserResponse promoteUser(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> CustomException.notFound("User not found"));
        user.setRole(Role.ROLE_ADMIN);
        return UserResponse.from(userRepository.save(user));
    }
}
