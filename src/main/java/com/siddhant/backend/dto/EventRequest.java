package com.siddhant.backend.dto;

import com.siddhant.backend.entity.Event;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventRequest {

    @NotBlank(message = "Event code is required")
    @Size(min = 3, max = 20, message = "Event code must be between 3 and 20 characters")
    private String eventCode;

    @NotBlank(message = "Event name is required")
    @Size(max = 200, message = "Event name must not exceed 200 characters")
    private String name;

    @NotBlank(message = "Venue is required")
    @Size(max = 200, message = "Venue must not exceed 200 characters")
    private String venue;

    @NotNull(message = "Category is required")
    private Event.EventCategory category;

    @NotNull(message = "Event date and time is required")
    @Future(message = "Event date and time must be in the future")
    private LocalDateTime eventDateTime;

    @NotNull(message = "Ticket price is required")
    @Positive(message = "Ticket price must be positive")
    @DecimalMin(value = "0.01", message = "Ticket price must be at least 0.01")
    @Digits(integer = 10, fraction = 2, message = "Ticket price must have at most 2 decimal places")
    private BigDecimal ticketPrice;

    @NotNull(message = "Seats available is required")
    @Positive(message = "Seats available must be positive")
    private Integer seatsAvailable;
}
