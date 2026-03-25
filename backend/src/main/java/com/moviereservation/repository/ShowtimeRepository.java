package com.moviereservation.repository;

import com.moviereservation.model.Showtime;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    @Query("SELECT s FROM Showtime s JOIN FETCH s.movie JOIN FETCH s.theater " +
           "WHERE s.startTime >= :start AND s.startTime < :end ORDER BY s.startTime")
    List<Showtime> findByDate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT s FROM Showtime s JOIN FETCH s.movie JOIN FETCH s.theater " +
           "WHERE s.movie.id = :movieId AND s.startTime >= :start AND s.startTime < :end ORDER BY s.startTime")
    List<Showtime> findByMovieAndDate(@Param("movieId") Long movieId,
                                      @Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Showtime s WHERE s.id = :id")
    Optional<Showtime> findByIdWithLock(@Param("id") Long id);

    @Query("SELECT s FROM Showtime s JOIN FETCH s.movie JOIN FETCH s.theater WHERE s.movie.id = :movieId ORDER BY s.startTime")
    List<Showtime> findByMovieId(@Param("movieId") Long movieId);
}
