package com.moviereservation.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class CreateReservationRequest {
    @NotNull private Long showtimeId;
    @NotEmpty private List<Long> seatIds;
}
