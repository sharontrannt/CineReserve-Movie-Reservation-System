-- ============================================================
--  CineReserve - Full Database Script
--  MySQL 8.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS moviereservation
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE moviereservation;

-- ============================================================
--  SCHEMA
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL DEFAULT 'ROLE_USER',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS movies (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    description       TEXT,
    poster_url        VARCHAR(500),
    genre             VARCHAR(50),
    duration_minutes  INT          NOT NULL DEFAULT 120,
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS theaters (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    total_rows    INT          NOT NULL,
    seats_per_row INT          NOT NULL
);

CREATE TABLE IF NOT EXISTS seats (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    theater_id  BIGINT      NOT NULL,
    row_label   CHAR(1)     NOT NULL,
    seat_number INT         NOT NULL,
    UNIQUE KEY uq_seat (theater_id, row_label, seat_number),
    CONSTRAINT fk_seat_theater FOREIGN KEY (theater_id) REFERENCES theaters(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS showtimes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id    BIGINT         NOT NULL,
    theater_id  BIGINT         NOT NULL,
    start_time  DATETIME       NOT NULL,
    end_time    DATETIME       NOT NULL,
    price       DECIMAL(10,2)  NOT NULL,
    created_at  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_showtime_movie   FOREIGN KEY (movie_id)   REFERENCES movies(id)   ON DELETE CASCADE,
    CONSTRAINT fk_showtime_theater FOREIGN KEY (theater_id) REFERENCES theaters(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reservations (
    id           BIGINT         AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT         NOT NULL,
    showtime_id  BIGINT         NOT NULL,
    status       VARCHAR(20)    NOT NULL DEFAULT 'CONFIRMED',
    total_price  DECIMAL(10,2)  NOT NULL,
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_res_user     FOREIGN KEY (user_id)     REFERENCES users(id)     ON DELETE CASCADE,
    CONSTRAINT fk_res_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reservation_seats (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_id  BIGINT NOT NULL,
    seat_id         BIGINT NOT NULL,
    UNIQUE KEY uq_res_seat (reservation_id, seat_id),
    CONSTRAINT fk_rs_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE,
    CONSTRAINT fk_rs_seat        FOREIGN KEY (seat_id)        REFERENCES seats(id)        ON DELETE CASCADE
);

-- ============================================================
--  SEED DATA
-- ============================================================

-- Users (passwords are BCrypt of: admin123, john123)
INSERT INTO users (username, email, password, role) VALUES
('admin', 'admin@cinereserve.com',
 '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'ROLE_ADMIN'),
('john', 'john@example.com',
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ROLE_USER');

-- Movies
INSERT INTO movies (title, description, poster_url, genre, duration_minutes) VALUES
('The Dark Knight',
 'When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.',
 'https://image.tmdb.org/t/p/w500/qJ2tW6WMUDux911r6m7haRef0WH.jpg',
 'Action', 152),

('Inception',
 'A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.',
 'https://image.tmdb.org/t/p/w500/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg',
 'Sci-Fi', 148),

('Interstellar',
 'A team of explorers travel through a wormhole in space in an attempt to ensure humanity survival.',
 'https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg',
 'Sci-Fi', 169),

('The Shawshank Redemption',
 'Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.',
 'https://image.tmdb.org/t/p/w500/lyQBXzOQSuE59IsHyhrp0qIiPAz.jpg',
 'Drama', 142),

('Avengers: Endgame',
 'After the devastating events of Avengers: Infinity War, the universe is in ruins. With the help of remaining allies, the Avengers assemble once more.',
 'https://image.tmdb.org/t/p/w500/or06FN3Dka5tukK1e9sl16pB3iy.jpg',
 'Action', 181);

-- Theaters
INSERT INTO theaters (name, total_rows, seats_per_row) VALUES
('Hall 1 - Main Screen', 8, 10),
('Hall 2 - VIP Screen',  6, 12);

-- Seats for Hall 1 (rows A-H, 10 seats each = 80 seats)
INSERT INTO seats (theater_id, row_label, seat_number)
SELECT 1, c, n
FROM
    (SELECT 'A' c UNION SELECT 'B' UNION SELECT 'C' UNION SELECT 'D'
     UNION SELECT 'E' UNION SELECT 'F' UNION SELECT 'G' UNION SELECT 'H') rows,
    (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5
     UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) nums;

-- Seats for Hall 2 (rows A-F, 12 seats each = 72 seats)
INSERT INTO seats (theater_id, row_label, seat_number)
SELECT 2, c, n
FROM
    (SELECT 'A' c UNION SELECT 'B' UNION SELECT 'C'
     UNION SELECT 'D' UNION SELECT 'E' UNION SELECT 'F') rows,
    (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6
     UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION SELECT 11 UNION SELECT 12) nums;

-- Showtimes (relative to a fixed date; adjust as needed)
INSERT INTO showtimes (movie_id, theater_id, start_time, end_time, price) VALUES
-- Today
(1, 1, DATE_ADD(CURDATE(), INTERVAL  9 HOUR), DATE_ADD(CURDATE(), INTERVAL 11 HOUR + 32 MINUTE), 12.50),
(2, 2, DATE_ADD(CURDATE(), INTERVAL 13 HOUR), DATE_ADD(CURDATE(), INTERVAL 15 HOUR + 28 MINUTE), 15.00),
(3, 1, DATE_ADD(CURDATE(), INTERVAL 17 HOUR), DATE_ADD(CURDATE(), INTERVAL 19 HOUR + 49 MINUTE), 12.50),
-- Tomorrow
(4, 2, DATE_ADD(CURDATE(), INTERVAL 25 HOUR), DATE_ADD(CURDATE(), INTERVAL 27 HOUR + 22 MINUTE), 10.00),
(5, 1, DATE_ADD(CURDATE(), INTERVAL 29 HOUR), DATE_ADD(CURDATE(), INTERVAL 32 HOUR +  1 MINUTE), 14.00),
(1, 2, DATE_ADD(CURDATE(), INTERVAL 33 HOUR), DATE_ADD(CURDATE(), INTERVAL 35 HOUR + 32 MINUTE), 15.00),
-- Day after tomorrow
(2, 1, DATE_ADD(CURDATE(), INTERVAL 49 HOUR), DATE_ADD(CURDATE(), INTERVAL 51 HOUR + 28 MINUTE), 12.50),
(3, 2, DATE_ADD(CURDATE(), INTERVAL 53 HOUR), DATE_ADD(CURDATE(), INTERVAL 55 HOUR + 49 MINUTE), 15.00);
