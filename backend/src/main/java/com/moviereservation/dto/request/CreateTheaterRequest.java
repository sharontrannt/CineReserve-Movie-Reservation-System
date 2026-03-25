package com.moviereservation.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateTheaterRequest {
    @NotBlank private String name;
    @Min(1) @Max(26) private Integer totalRows;
    @Min(1) @Max(30) private Integer seatsPerRow;
}
