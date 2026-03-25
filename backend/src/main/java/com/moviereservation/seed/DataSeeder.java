package com.moviereservation.seed;

import com.moviereservation.model.*;
import com.moviereservation.repository.*;
import com.moviereservation.service.TheaterService;
import com.moviereservation.dto.request.CreateTheaterRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final ShowtimeRepository showtimeRepository;
    private final TheaterService theaterService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername("admin")) {
            log.info("Seed data already exists, skipping...");
            return;
        }
        log.info("Seeding initial data...");

        // Admin user
        User admin = User.builder()
            .username("admin")
            .email("admin@cinema.com")
            .password(passwordEncoder.encode("admin123"))
            .role(Role.ROLE_ADMIN)
            .build();
        userRepository.save(admin);

        // Regular user
        User user = User.builder()
            .username("john")
            .email("john@example.com")
            .password(passwordEncoder.encode("john123"))
            .role(Role.ROLE_USER)
            .build();
        userRepository.save(user);

        // Theaters
        CreateTheaterRequest t1 = new CreateTheaterRequest();
        t1.setName("Cinema Hall 1"); t1.setTotalRows(8); t1.setSeatsPerRow(10);
        theaterService.create(t1);

        CreateTheaterRequest t2 = new CreateTheaterRequest();
        t2.setName("Cinema Hall 2"); t2.setTotalRows(6); t2.setSeatsPerRow(12);
        theaterService.create(t2);

        List<Theater> theaters = theaterRepository.findAll();
        Theater hall1 = theaters.get(0);
        Theater hall2 = theaters.get(1);

        // Movies
        Movie m1 = movieRepository.save(Movie.builder()
            .title("The Dark Knight")
            .description("When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.")
            .posterUrl("https://m.media-amazon.com/images/M/MV5BMTMxNTMwODM0NF5BMl5BanBnXkFtZTcwODAyMTk2Mw@@._V1_.jpg")
            .genre("Action")
            .durationMinutes(152)
            .build());

        Movie m2 = movieRepository.save(Movie.builder()
            .title("Inception")
            .description("A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.")
            .posterUrl("https://m.media-amazon.com/images/M/MV5BMjAxMzY3NjcxNF5BMl5BanBnXkFtZTcwNTI5OTM0Mw@@._V1_.jpg")
            .genre("Sci-Fi")
            .durationMinutes(148)
            .build());

        Movie m3 = movieRepository.save(Movie.builder()
            .title("Interstellar")
            .description("A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.")
            .posterUrl("https://m.media-amazon.com/images/M/MV5BZjdkOTU3MDktN2IxOS00OGEyLWFmMjktY2FiMmZkNWIyODZiXkEyXkFqcGdeQXVyMTMxODk2OTU@._V1_.jpg")
            .genre("Sci-Fi")
            .durationMinutes(169)
            .build());

        Movie m4 = movieRepository.save(Movie.builder()
            .title("The Shawshank Redemption")
            .description("Over the course of several years, two convicts form a friendship, seeking consolation and, eventually, redemption through basic compassion.")
            .posterUrl("https://m.media-amazon.com/images/M/MV5BNDE3ODcxYzMtY2YzZC00NmNlLWJiNDMtZDViZWM2MzIxZDYwXkEyXkFqcGdeQXVyNjAwNDUxODI@._V1_.jpg")
            .genre("Drama")
            .durationMinutes(142)
            .build());

        Movie m5 = movieRepository.save(Movie.builder()
            .title("Avengers: Endgame")
            .description("After the devastating events of Infinity War, the Avengers assemble once more in order to reverse Thanos' actions and restore balance to the universe.")
            .posterUrl("https://m.media-amazon.com/images/M/MV5BMTc5MDE2ODcwNV5BMl5BanBnXkFtZTgwMzI2NzQ2NzM@._V1_.jpg")
            .genre("Action")
            .durationMinutes(181)
            .build());

        // Showtimes for today and next 3 days
        LocalDateTime base = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0).plusDays(1);

        showtimeRepository.save(Showtime.builder().movie(m1).theater(hall1)
            .startTime(base.withHour(10)).endTime(base.withHour(10).plusMinutes(152))
            .price(BigDecimal.valueOf(12.50)).build());
        showtimeRepository.save(Showtime.builder().movie(m1).theater(hall1)
            .startTime(base.withHour(15)).endTime(base.withHour(15).plusMinutes(152))
            .price(BigDecimal.valueOf(14.50)).build());
        showtimeRepository.save(Showtime.builder().movie(m2).theater(hall2)
            .startTime(base.withHour(11)).endTime(base.withHour(11).plusMinutes(148))
            .price(BigDecimal.valueOf(13.00)).build());
        showtimeRepository.save(Showtime.builder().movie(m2).theater(hall1)
            .startTime(base.withHour(19)).endTime(base.withHour(19).plusMinutes(148))
            .price(BigDecimal.valueOf(15.00)).build());
        showtimeRepository.save(Showtime.builder().movie(m3).theater(hall2)
            .startTime(base.plusDays(1).withHour(14)).endTime(base.plusDays(1).withHour(14).plusMinutes(169))
            .price(BigDecimal.valueOf(14.00)).build());
        showtimeRepository.save(Showtime.builder().movie(m4).theater(hall1)
            .startTime(base.plusDays(1).withHour(17)).endTime(base.plusDays(1).withHour(17).plusMinutes(142))
            .price(BigDecimal.valueOf(12.00)).build());
        showtimeRepository.save(Showtime.builder().movie(m5).theater(hall2)
            .startTime(base.plusDays(2).withHour(10)).endTime(base.plusDays(2).withHour(10).plusMinutes(181))
            .price(BigDecimal.valueOf(16.00)).build());
        showtimeRepository.save(Showtime.builder().movie(m5).theater(hall1)
            .startTime(base.plusDays(2).withHour(15)).endTime(base.plusDays(2).withHour(15).plusMinutes(181))
            .price(BigDecimal.valueOf(18.00)).build());

        log.info("Seed data created successfully!");
        log.info("Admin login: admin / admin123");
        log.info("User login: john / john123");
    }
}
