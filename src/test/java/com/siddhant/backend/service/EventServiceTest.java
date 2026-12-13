package com.siddhant.backend.service;

import com.siddhant.backend.dto.EventRequest;
import com.siddhant.backend.entity.Event;
import com.siddhant.backend.exception.DuplicateResourceException;
import com.siddhant.backend.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    @Test
    void createRejectsDuplicateEventCode() {
        when(eventRepository.existsByEventCode("DUPLICATE")).thenReturn(true);

        assertThatThrownBy(() -> eventService.create(eventRequest("DUPLICATE")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("DUPLICATE");

        verify(eventRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateAllowsExistingEventToKeepItsOwnCode() {
        Event existing = Event.builder().id(3L).eventCode("SAME").build();
        when(eventRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(existing));
        when(eventRepository.findByEventCode("SAME")).thenReturn(Optional.of(existing));
        when(eventRepository.saveAndFlush(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        eventService.update(3L, eventRequest("SAME"));

        verify(eventRepository).saveAndFlush(existing);
    }

    @Test
    void updateRejectsCodeOwnedByAnotherEvent() {
        Event existing = Event.builder().id(3L).eventCode("OLD").build();
        EventRequest request = eventRequest("TAKEN");
        when(eventRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(existing));
        when(eventRepository.findByEventCode("TAKEN")).thenReturn(Optional.of(
                Event.builder().id(4L).eventCode("TAKEN").build()));

        assertThatThrownBy(() -> eventService.update(3L, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("TAKEN");

        verify(eventRepository, never()).saveAndFlush(any());
    }

    private EventRequest eventRequest(String code) {
        return new EventRequest(
                code,
                "A show",
                "Main hall",
                Event.EventCategory.CONCERT,
                LocalDateTime.now().plusDays(5),
                new BigDecimal("10.00"),
                40
        );
    }
}
