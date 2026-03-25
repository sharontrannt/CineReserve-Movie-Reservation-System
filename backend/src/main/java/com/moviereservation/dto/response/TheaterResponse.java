package com.moviereservation.dto.response;

import com.moviereservation.model.Theater;
import lombok.Data;

@Data
public class TheaterResponse {
    private Long id;
    private String name;
    private Integer totalRows;
    private Integer seatsPerRow;
    private Integer totalSeats;

    public static TheaterResponse from(Theater t) {
        TheaterResponse r = new TheaterResponse();
        r.setId(t.getId());
        r.setName(t.getName());
        r.setTotalRows(t.getTotalRows());
        r.setSeatsPerRow(t.getSeatsPerRow());
        r.setTotalSeats(t.getTotalRows() * t.getSeatsPerRow());
        return r;
    }
}
