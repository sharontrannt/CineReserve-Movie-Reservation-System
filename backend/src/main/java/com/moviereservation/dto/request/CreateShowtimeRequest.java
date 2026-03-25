package com.moviereservation.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateShowtimeRequest {
    @NotNull private Long movieId;
    @NotNull private Long theaterId;
    @NotNull private LocalDateTime startTime;
    @NotNull private LocalDateTime endTime;
    @NotNull @DecimalMin("0.0") private BigDecimal price;
}
