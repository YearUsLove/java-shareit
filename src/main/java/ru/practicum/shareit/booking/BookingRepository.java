package ru.practicum.shareit.booking;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.practicum.shareit.booking.model.Status;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByBookerId(Long bookerId, Sort sort);

    List<Booking> findByBookerIdAndStatus(Long bookerId, Status status, Sort sort);

    List<Booking> findByBookerIdAndStartIsAfter(Long bookerId, LocalDateTime now, Sort sort);

    List<Booking> findByBookerIdAndEndIsBefore(Long bookerId, LocalDateTime now, Sort sort);

    List<Booking> findByBookerIdAndStartIsBeforeAndEndIsAfter(Long bookerId, LocalDateTime s, LocalDateTime e, Sort sort);

    List<Booking> findByItemOwnerId(Long ownerId, Sort sort);

    List<Booking> findByItemOwnerIdAndStatus(Long ownerId, Status status, Sort sort);

    List<Booking> findByItemOwnerIdAndStartIsAfter(Long ownerId, LocalDateTime now, Sort sort);

    List<Booking> findByItemOwnerIdAndEndIsBefore(Long ownerId, LocalDateTime now, Sort sort);

    List<Booking> findByItemOwnerIdAndStartIsBeforeAndEndIsAfter(Long ownerId, LocalDateTime s, LocalDateTime e, Sort sort);

    @Query("select b from Booking b " +
           "where b.item.id = ?1 and b.status = 'APPROVED' " +
           "  and b.end < ?2 and b.start < ?3 order by b.end desc")
    List<Booking> findLastBooking(Long itemId, LocalDateTime now, LocalDateTime startThreshold);

    @Query("select b from Booking b " +
           "where b.item.id = ?1 and b.status = 'APPROVED' " +
           "  and b.start > ?2 order by b.start asc")
    List<Booking> findNextBooking(Long itemId, LocalDateTime now);

    @Query("select case when count(b) > 0 then true else false end " +
           "from Booking b " +
           "where b.item.id = ?1 and b.booker.id = ?2 " +
           "  and b.status = 'APPROVED' and b.end < ?3")
    boolean existsCompletedBooking(Long itemId, Long bookerId, LocalDateTime now);
}
