package com.example.concairge.booking.repository;

import com.example.concairge.booking.entity.Booking;
import com.example.concairge.common.constants.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Page<Booking> findByRenterId(Long renterId, Pageable pageable);

    Page<Booking> findByOwnerId(Long ownerId, Pageable pageable);

    Page<Booking> findByApartmentId(Long apartmentId, Pageable pageable);

    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    List<Booking> findByRenterIdAndStatus(Long renterId, BookingStatus status);

    Optional<Booking> findByIdAndRenterId(Long id, Long renterId);

    Optional<Booking> findByIdAndOwnerId(Long id, Long ownerId);

    @Query("SELECT b FROM Booking b WHERE b.apartmentId = :apartmentId AND " +
           "b.status IN ('PENDING_APPROVAL', 'PAYMENT_PENDING', 'CONFIRMED', 'IN_PROGRESS') AND " +
           "((b.startDate <= :endDate AND b.endDate >= :startDate))")
    List<Booking> findOverlappingBookings(
            @Param("apartmentId") Long apartmentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING_APPROVAL' AND " +
           "b.paymentReminderSent = false AND b.createdAt <= :reminderThreshold")
    List<Booking> findBookingsNeedingPaymentReminder(@Param("reminderThreshold") LocalDateTime reminderThreshold);

    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING_APPROVAL' AND " +
           "b.expiresAt <= :now")
    List<Booking> findExpiredPendingBookings(@Param("now") LocalDateTime now);

    @Query("SELECT b FROM Booking b WHERE b.status = 'IN_PROGRESS' AND " +
           "b.endDate < :today")
    List<Booking> findCompletedBookings(@Param("today") LocalDate today);

    long countByApartmentIdAndStatus(Long apartmentId, BookingStatus status);

    long countByRenterIdAndStatus(Long renterId, BookingStatus status);

    long countByStatus(BookingStatus status);

    boolean existsByIdAndRenterId(Long id, Long renterId);

    boolean existsByIdAndOwnerId(Long id, Long ownerId);

    boolean existsByApartmentId(Long apartmentId);
}
