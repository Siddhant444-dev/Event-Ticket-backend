package com.siddhant.backend.dto;

import com.siddhant.backend.entity.Event;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventResponse {

    private Long id;
    private String eventCode;
    private String name;
    private String venue;
    private Event.EventCategory category;
    private LocalDateTime eventDateTime;
    private BigDecimal ticketPrice;
    private Integer seatsAvailable;
}
