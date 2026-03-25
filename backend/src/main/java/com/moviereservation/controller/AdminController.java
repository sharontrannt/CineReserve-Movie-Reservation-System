package com.moviereservation.controller;

import com.moviereservation.dto.response.*;
import com.moviereservation.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        return ResponseEntity.ok(adminService.getAllReservations());
    }

    @GetMapping("/reports")
    public ResponseEntity<AdminReportResponse> getReport() {
        return ResponseEntity.ok(adminService.getReport());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}/promote")
    public ResponseEntity<UserResponse> promoteUser(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.promoteUser(id));
    }
}
