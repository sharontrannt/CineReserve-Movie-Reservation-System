package com.moviereservation.repository;

import com.moviereservation.model.ReservationSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReservationSeatRepository extends JpaRepository<ReservationSeat, Long> {

    @Query("SELECT rs.seat.id FROM ReservationSeat rs " +
           "WHERE rs.reservation.showtime.id = :showtimeId " +
           "AND rs.reservation.status = 'CONFIRMED'")
    List<Long> findTakenSeatIdsByShowtimeId(@Param("showtimeId") Long showtimeId);
}
