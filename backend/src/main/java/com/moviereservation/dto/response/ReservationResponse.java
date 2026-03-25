package com.moviereservation.dto.response;

import com.moviereservation.model.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class ReservationResponse {
    private Long id;
    private Long userId;
    private String username;
    private Long showtimeId;
    private String movieTitle;
    private String theaterName;
    private LocalDateTime showStartTime;
    private LocalDateTime showEndTime;
    private BigDecimal totalPrice;
    private String status;
    private LocalDateTime createdAt;
    private List<SeatInfo> seats;

    @Data
    public static class SeatInfo {
        private Long id;
        private String rowLabel;
        private Integer seatNumber;
    }

    public static ReservationResponse from(Reservation res) {
        ReservationResponse r = new ReservationResponse();
        r.setId(res.getId());
        r.setUserId(res.getUser().getId());
        r.setUsername(res.getUser().getUsername());
        r.setShowtimeId(res.getShowtime().getId());
        r.setMovieTitle(res.getShowtime().getMovie().getTitle());
        r.setTheaterName(res.getShowtime().getTheater().getName());
        r.setShowStartTime(res.getShowtime().getStartTime());
        r.setShowEndTime(res.getShowtime().getEndTime());
        r.setTotalPrice(res.getTotalPrice());
        r.setStatus(res.getStatus().name());
        r.setCreatedAt(res.getCreatedAt());
        if (res.getReservationSeats() != null) {
            r.setSeats(res.getReservationSeats().stream().map(rs -> {
                SeatInfo si = new SeatInfo();
                si.setId(rs.getSeat().getId());
                si.setRowLabel(rs.getSeat().getRowLabel());
                si.setSeatNumber(rs.getSeat().getSeatNumber());
                return si;
            }).collect(Collectors.toList()));
        }
        return r;
    }
}
