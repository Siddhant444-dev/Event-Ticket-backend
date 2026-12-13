package com.siddhant.backend.dto;

import com.siddhant.backend.entity.Booking;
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
public class BookingResponse {

    private Long id;
    private Long eventId;
    private String eventName;
    private Integer numberOfTickets;
    private BigDecimal totalPrice;
    private LocalDateTime bookingDateTime;
    private Booking.BookingStatus status;
}
