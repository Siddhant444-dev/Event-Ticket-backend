package com.siddhant.backend.repository;

import com.siddhant.backend.entity.Event;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class EventRepositoryTest {

    @Autowired
    private EventRepository eventRepository;

    @Test
    void upcomingAndSearchQueriesReturnOnlyMatchingFutureEvents() {
        LocalDateTime now = LocalDateTime.now();
        Event matching = eventRepository.saveAndFlush(event(
                "JAZZ-NIGHT", "Jazz Night", "Main Hall",
                now.plusDays(2), new BigDecimal("25.00"), 30));
        eventRepository.saveAndFlush(event(
                "OLD-SHOW", "Jazz Archive", "Main Hall",
                now.minusDays(1), new BigDecimal("25.00"), 30));
        eventRepository.saveAndFlush(event(
                "OTHER-VENUE", "Jazz Night", "Arena",
                now.plusDays(3), new BigDecimal("25.00"), 30));

        assertThat(eventRepository.findUpcomingEvents(now))
                .extracting(Event::getEventCode)
                .containsExactly("JAZZ-NIGHT", "OTHER-VENUE");
        assertThat(eventRepository.searchEvents(
                "jazz",
                "main",
                Event.EventCategory.CONCERT,
                new BigDecimal("20.00"),
                new BigDecimal("30.00"),
                now.plusDays(1),
                now.plusDays(3),
                now))
                .extracting(Event::getId)
                .containsExactly(matching.getId());
        assertThat(eventRepository.searchEvents(
                null, null, null, null, null, null, null, now))
                .extracting(Event::getEventCode)
                .containsExactly("JAZZ-NIGHT", "OTHER-VENUE");
    }

    private Event event(
            String code,
            String name,
            String venue,
            LocalDateTime dateTime,
            BigDecimal price,
            int seats
    ) {
        return Event.builder()
                .eventCode(code)
                .name(name)
                .venue(venue)
                .category(Event.EventCategory.CONCERT)
                .eventDateTime(dateTime)
                .ticketPrice(price)
                .seatsAvailable(seats)
                .build();
    }
}
