package com.siddhant.backend.service;

import com.siddhant.backend.entity.Booking;
import com.siddhant.backend.entity.Event;
import com.siddhant.backend.entity.User;
import com.siddhant.backend.dto.BookingResponse;
import com.siddhant.backend.exception.BusinessRuleException;
import com.siddhant.backend.repository.BookingRepository;
import com.siddhant.backend.repository.EventRepository;
import com.siddhant.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;

    private Event event;
    private User user;

    @BeforeEach
    void setUp() {
        event = Event.builder()
                .id(1L)
                .eventCode("LIVE2027")
                .name("Live show")
                .eventDateTime(LocalDateTime.now().plusDays(2))
                .ticketPrice(new BigDecimal("25.50"))
                .seatsAvailable(5)
                .build();
        user = User.builder().id(1L).username("attendee").build();
        lenient().when(eventRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(event));
        lenient().when(userRepository.findByUsername("attendee")).thenReturn(Optional.of(user));
    }

    @Test
    void bookingStoresPriceSnapshotAndDecrementsAvailableSeats() {
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse booking = bookingService.book(1L, "attendee", 2);

        assertThat(booking.getNumberOfTickets()).isEqualTo(2);
        assertThat(booking.getTotalPrice()).isEqualByComparingTo("51.00");
        assertThat(booking.getStatus()).isEqualTo(Booking.BookingStatus.CONFIRMED);
        assertThat(booking.getBookingDateTime()).isNotNull();
        assertThat(event.getSeatsAvailable()).isEqualTo(3);
        verify(eventRepository).save(event);
    }

    @Test
    void bookingMoreTicketsThanAvailableDoesNotChangeSeats() {
        assertThatThrownBy(() -> bookingService.book(1L, "attendee", 6))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("available");

        assertThat(event.getSeatsAvailable()).isEqualTo(5);
        verify(bookingRepository, never()).save(any());
        verify(eventRepository, never()).save(any());
    }

    @Test
    void bookingPastEventIsRejectedWithoutChangingSeats() {
        event.setEventDateTime(LocalDateTime.now().minusMinutes(1));

        assertThatThrownBy(() -> bookingService.book(1L, "attendee", 1))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("past");

        assertThat(event.getSeatsAvailable()).isEqualTo(5);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookingRejectsZeroTicketsWithoutChangingSeats() {
        assertThatThrownBy(() -> bookingService.book(1L, "attendee", 0))
                .isInstanceOf(BusinessRuleException.class);

        assertThat(event.getSeatsAvailable()).isEqualTo(5);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void cancellationRestoresSeatsAndCannotBeRepeated() {
        Booking booking = Booking.builder()
                .id(8L)
                .user(user)
                .event(event)
                .numberOfTickets(2)
                .totalPrice(new BigDecimal("51.00"))
                .bookingDateTime(LocalDateTime.now().minusHours(1))
                .status(Booking.BookingStatus.CONFIRMED)
                .build();
        when(bookingRepository.findByIdAndUserForUpdate(8L, user)).thenReturn(Optional.of(booking));

        bookingService.cancel(8L, "attendee");

        assertThat(booking.getStatus()).isEqualTo(Booking.BookingStatus.CANCELLED);
        assertThat(event.getSeatsAvailable()).isEqualTo(7);
        verify(eventRepository).save(event);
        verify(bookingRepository).save(booking);

        assertThatThrownBy(() -> bookingService.cancel(8L, "attendee"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already been cancelled");
    }

    @Test
    void cancellationAfterEventHasStartedIsRejected() {
        event.setEventDateTime(LocalDateTime.now().minusMinutes(1));
        Booking booking = Booking.builder()
                .id(8L)
                .user(user)
                .event(event)
                .numberOfTickets(2)
                .status(Booking.BookingStatus.CONFIRMED)
                .build();
        when(bookingRepository.findByIdAndUserForUpdate(8L, user)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.cancel(8L, "attendee"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("started");

        assertThat(booking.getStatus()).isEqualTo(Booking.BookingStatus.CONFIRMED);
        assertThat(event.getSeatsAvailable()).isEqualTo(5);
        verify(bookingRepository, never()).save(any());
    }
}
