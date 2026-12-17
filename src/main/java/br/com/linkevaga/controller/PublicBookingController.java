package br.com.linkevaga.controller;

import br.com.linkevaga.dto.*;
import br.com.linkevaga.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/{slug}")
public class PublicBookingController {

    private final BookingService bookingService;

    public PublicBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ProfessionalProfileResponse getProfile(@PathVariable String slug) {
        return bookingService.getPublicProfile(slug);
    }

    @GetMapping("/availability")
    public List<LocalTime> getAvailability(
        @PathVariable String slug,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam UUID serviceId
    ) {
        return bookingService.getAvailableSlots(slug, date, serviceId);
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse createAppointment(
        @PathVariable String slug,
        @RequestBody @Valid CreateAppointmentRequest request
    ) {
        return bookingService.createAppointment(slug, request);
    }
}
