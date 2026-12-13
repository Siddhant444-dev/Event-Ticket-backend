package com.siddhant.backend.repository;

import com.siddhant.backend.entity.Booking;
import com.siddhant.backend.entity.Booking.BookingStatus;
import com.siddhant.backend.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserOrderByBookingDateTimeDesc(User user);

    Optional<Booking> findByIdAndUser(Long id, User user);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id AND b.user = :user")
    Optional<Booking> findByIdAndUserForUpdate(@Param("id") Long id, @Param("user") User user);

    List<Booking> findByEventIdAndStatus(Long eventId, BookingStatus status);

    boolean existsByEventId(Long eventId);
}
