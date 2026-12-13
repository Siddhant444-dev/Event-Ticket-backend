package com.siddhant.backend.controller;

import com.siddhant.backend.dto.AddSeatsRequest;
import com.siddhant.backend.dto.BookingRequest;
import com.siddhant.backend.dto.BookingResponse;
import com.siddhant.backend.dto.EventRequest;
import com.siddhant.backend.dto.EventResponse;
import com.siddhant.backend.entity.Event;
import com.siddhant.backend.service.BookingService;
import com.siddhant.backend.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final BookingService bookingService;

    @GetMapping
    public List<EventResponse> listUpcoming() {
        return eventService.listUpcoming();
    }

    @GetMapping("/search")
    public List<EventResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String venue,
            @RequestParam(required = false) Event.EventCategory category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate
    ) {
        return eventService.search(name, venue, category, minPrice, maxPrice, startDate, endDate);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public EventResponse create(@Valid @RequestBody EventRequest request) {
        return eventService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return eventService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        eventService.delete(id);
    }

    @PostMapping("/{id}/add-seats")
    @PreAuthorize("hasRole('ADMIN')")
    public EventResponse addSeats(@PathVariable Long id, @Valid @RequestBody AddSeatsRequest request) {
        return eventService.addSeats(id, request.getSeats());
    }

    @PostMapping("/{id}/book")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(
            @PathVariable Long id,
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return bookingService.book(id, principal.getUsername(), request.getTickets());
    }
}
