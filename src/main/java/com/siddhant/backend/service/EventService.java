package com.siddhant.backend.service;

import com.siddhant.backend.dto.EventRequest;
import com.siddhant.backend.dto.EventResponse;
import com.siddhant.backend.entity.Event;
import com.siddhant.backend.exception.BusinessRuleException;
import com.siddhant.backend.exception.DuplicateResourceException;
import com.siddhant.backend.exception.ResourceNotFoundException;
import com.siddhant.backend.repository.BookingRepository;
import com.siddhant.backend.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public EventResponse create(EventRequest request) {
        String eventCode = request.getEventCode().trim();
        if (eventRepository.existsByEventCode(eventCode)) {
            throw duplicateCode(request.getEventCode());
        }
        Event event = new Event();
        applyRequest(event, request);
        return toResponse(saveWithDuplicateHandling(event));
    }

    @Transactional
    public EventResponse update(Long id, EventRequest request) {
        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
        String eventCode = request.getEventCode().trim();
        eventRepository.findByEventCode(eventCode)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw duplicateCode(eventCode);
                });
        applyRequest(event, request);
        return toResponse(saveWithDuplicateHandling(event));
    }

    @Transactional(readOnly = true)
    public List<EventResponse> listUpcoming() {
        return eventRepository.findUpcomingEvents(LocalDateTime.now()).stream()
                .map(EventService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> search(
            String name,
            String venue,
            Event.EventCategory category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BusinessRuleException("Minimum price cannot exceed maximum price");
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessRuleException("Start date cannot be after end date");
        }
        return eventRepository.searchEvents(
                        blankToNull(name),
                        blankToNull(venue),
                        category,
                        minPrice,
                        maxPrice,
                        startDate,
                        endDate,
                        LocalDateTime.now())
                .stream()
                .map(EventService::toResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
        if (bookingRepository.existsByEventId(id)) {
            throw new BusinessRuleException("Cannot delete an event with booking history");
        }
        eventRepository.delete(event);
    }

    @Transactional
    public EventResponse addSeats(Long id, int seats) {
        if (seats < 1) {
            throw new BusinessRuleException("Seats to add must be at least 1");
        }
        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));
        try {
            event.setSeatsAvailable(Math.addExact(event.getSeatsAvailable(), seats));
        } catch (ArithmeticException exception) {
            throw new BusinessRuleException("Available seats exceed the supported limit");
        }
        return toResponse(eventRepository.save(event));
    }

    private Event saveWithDuplicateHandling(Event event) {
        try {
            return eventRepository.saveAndFlush(event);
        } catch (DataIntegrityViolationException exception) {
            throw duplicateCode(event.getEventCode());
        }
    }

    private static void applyRequest(Event event, EventRequest request) {
        event.setEventCode(request.getEventCode().trim());
        event.setName(request.getName().trim());
        event.setVenue(request.getVenue().trim());
        event.setCategory(request.getCategory());
        event.setEventDateTime(request.getEventDateTime());
        event.setTicketPrice(request.getTicketPrice());
        event.setSeatsAvailable(request.getSeatsAvailable());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static DuplicateResourceException duplicateCode(String code) {
        return new DuplicateResourceException("Event code already exists: " + code);
    }

    private static EventResponse toResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .eventCode(event.getEventCode())
                .name(event.getName())
                .venue(event.getVenue())
                .category(event.getCategory())
                .eventDateTime(event.getEventDateTime())
                .ticketPrice(event.getTicketPrice())
                .seatsAvailable(event.getSeatsAvailable())
                .build();
    }
}
