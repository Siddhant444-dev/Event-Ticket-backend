package com.siddhant.backend.repository;

import com.siddhant.backend.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    boolean existsByEventCode(String eventCode);

    java.util.Optional<Event> findByEventCode(String eventCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    java.util.Optional<Event> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT e FROM Event e WHERE e.eventDateTime > :now ORDER BY e.eventDateTime ASC")
    List<Event> findUpcomingEvents(@Param("now") LocalDateTime now);

    @Query("SELECT e FROM Event e WHERE " +
           "(:name IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:venue IS NULL OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%'))) AND " +
           "(:category IS NULL OR e.category = :category) AND " +
           "(:minPrice IS NULL OR e.ticketPrice >= :minPrice) AND " +
           "(:maxPrice IS NULL OR e.ticketPrice <= :maxPrice) AND " +
           "(:startDate IS NULL OR e.eventDateTime >= :startDate) AND " +
           "(:endDate IS NULL OR e.eventDateTime <= :endDate) AND " +
           "e.eventDateTime > :now " +
           "ORDER BY e.eventDateTime ASC")
    List<Event> searchEvents(
            @Param("name") String name,
            @Param("venue") String venue,
            @Param("category") Event.EventCategory category,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("now") LocalDateTime now
    );
}
