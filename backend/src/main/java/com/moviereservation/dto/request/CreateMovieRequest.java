package com.moviereservation.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateMovieRequest {
    @NotBlank private String title;
    private String description;
    private String posterUrl;
    @NotBlank private String genre;
    @Min(1) private Integer durationMinutes;
}
