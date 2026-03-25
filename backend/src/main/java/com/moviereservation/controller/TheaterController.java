package com.moviereservation.controller;

import com.moviereservation.dto.request.CreateTheaterRequest;
import com.moviereservation.dto.response.TheaterResponse;
import com.moviereservation.service.TheaterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/theaters")
@RequiredArgsConstructor
public class TheaterController {

    private final TheaterService theaterService;

    @GetMapping
    public ResponseEntity<List<TheaterResponse>> getAll() {
        return ResponseEntity.ok(theaterService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TheaterResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(theaterService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TheaterResponse> create(@Valid @RequestBody CreateTheaterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theaterService.create(req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        theaterService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
