package com.moviereservation.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdminReportResponse {
    private long totalReservations;
    private long confirmedReservations;
    private long cancelledReservations;
    private BigDecimal totalRevenue;
    private long totalMovies;
    private long totalTheaters;
    private long totalUsers;
}
