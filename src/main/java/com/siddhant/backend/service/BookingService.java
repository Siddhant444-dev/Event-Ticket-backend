package com.siddhant.backend.service;

import com.siddhant.backend.dto.BookingResponse;
import com.siddhant.backend.entity.Booking;
import com.siddhant.backend.entity.Event;
import com.siddhant.backend.entity.User;
import com.siddhant.backend.exception.BusinessRuleException;
import com.siddhant.backend.exception.ResourceNotFoundException;
import com.siddhant.backend.repository.BookingRepository;
import com.siddhant.backend.repository.EventRepository;
import com.siddhant.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional
    public BookingResponse book(Long eventId, String username, Integer tickets) {
        if (tickets == null || tickets < 1) {
            throw new BusinessRuleException("Number of tickets must be at least 1");
        }
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));
        LocalDateTime now = LocalDateTime.now();
        if (!event.getEventDateTime().isAfter(now)) {
            throw new BusinessRuleException("This event has already started or is in the past");
        }
        if (tickets > event.getSeatsAvailable()) {
            throw new BusinessRuleException("Requested tickets exceed the seats available");
        }
        User user = findUser(username);

        Booking booking = Booking.builder()
                .user(user)
                .event(event)
                .numberOfTickets(tickets)
                .totalPrice(event.getTicketPrice().multiply(BigDecimal.valueOf(tickets)))
                .bookingDateTime(now)
                .status(Booking.BookingStatus.CONFIRMED)
                .build();
        event.setSeatsAvailable(event.getSeatsAvailable() - tickets);
        eventRepository.save(event);
        return toResponse(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> listMine(String username) {
        User user = findUser(username);
        return bookingRepository.findByUserOrderByBookingDateTimeDesc(user).stream()
                .map(BookingService::toResponse)
                .toList();
    }

    @Transactional
    public void cancel(Long bookingId, String username) {
        User user = findUser(username);
        Booking booking = bookingRepository.findByIdAndUserForUpdate(bookingId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new BusinessRuleException("Booking has already been cancelled");
        }
        Event event = eventRepository.findByIdForUpdate(booking.getEvent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Event", booking.getEvent().getId()));
        if (!event.getEventDateTime().isAfter(LocalDateTime.now())) {
            throw new BusinessRuleException("Booking cannot be cancelled after the event has started");
        }

        try {
            event.setSeatsAvailable(Math.addExact(event.getSeatsAvailable(), booking.getNumberOfTickets()));
        } catch (ArithmeticException exception) {
            throw new BusinessRuleException("Available seats exceed the supported limit");
        }
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        eventRepository.save(event);
        bookingRepository.save(booking);
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    private static BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .eventId(booking.getEvent().getId())
                .eventName(booking.getEvent().getName())
                .numberOfTickets(booking.getNumberOfTickets())
                .totalPrice(booking.getTotalPrice())
                .bookingDateTime(booking.getBookingDateTime())
                .status(booking.getStatus())
                .build();
    }
}
