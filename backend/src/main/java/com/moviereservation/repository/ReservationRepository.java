package com.moviereservation.repository;

import com.moviereservation.model.Reservation;
import com.moviereservation.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r JOIN FETCH r.showtime s JOIN FETCH s.movie JOIN FETCH s.theater " +
           "JOIN FETCH r.user WHERE r.user.id = :userId ORDER BY r.createdAt DESC")
    List<Reservation> findByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.showtime s JOIN FETCH s.movie JOIN FETCH s.theater " +
           "JOIN FETCH r.user ORDER BY r.createdAt DESC")
    List<Reservation> findAllWithDetails();

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.showtime.id = :showtimeId AND r.status = :status")
    long countByShowtimeIdAndStatus(@Param("showtimeId") Long showtimeId,
                                     @Param("status") ReservationStatus status);

    @Query("SELECT SUM(r.totalPrice) FROM Reservation r WHERE r.status = 'CONFIRMED' " +
           "AND r.createdAt >= :from AND r.createdAt < :to")
    java.math.BigDecimal sumRevenueByDateRange(@Param("from") LocalDateTime from,
                                                @Param("to") LocalDateTime to);
}
