package com.moviereservation.dto.response;

import com.moviereservation.model.Seat;
import lombok.Data;

@Data
public class SeatResponse {
    private Long id;
    private String rowLabel;
    private Integer seatNumber;
    private boolean taken;

    public static SeatResponse from(Seat s, boolean taken) {
        SeatResponse r = new SeatResponse();
        r.setId(s.getId());
        r.setRowLabel(s.getRowLabel());
        r.setSeatNumber(s.getSeatNumber());
        r.setTaken(taken);
        return r;
    }
}
