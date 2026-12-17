package ru.practicum.shareit.booking;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.booking.dto.BookingState;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private static final String HEADER = "X-Sharer-User-Id";
    private final BookingClient bookingClient;

    @PostMapping
    public ResponseEntity<Object> create(@RequestHeader(HEADER) Long userId,
                                         @Valid @RequestBody BookingRequestDto dto) {
        if (dto.getStart() != null && dto.getEnd() != null) {
            if (!dto.getStart().isBefore(dto.getEnd())) {
                return ResponseEntity.status(400)
                        .body(Map.of("error", "start must be before end"));
            }
            if (dto.getStart().isBefore(LocalDateTime.now().minusSeconds(10))) {
                return ResponseEntity.status(400)
                        .body(Map.of("error", "start must be in the future"));
            }
        }
        return bookingClient.create(userId, dto);
    }

    @PatchMapping("/{bookingId}")
    public ResponseEntity<Object> approve(@RequestHeader(HEADER) Long userId,
                                          @PathVariable Long bookingId,
                                          @RequestParam boolean approved) {
        return bookingClient.approve(userId, bookingId, approved);
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<Object> getById(@RequestHeader(HEADER) Long userId,
                                          @PathVariable Long bookingId) {
        return bookingClient.getBooking(userId, bookingId);
    }

    @GetMapping
    public ResponseEntity<Object> getAllByBooker(@RequestHeader(HEADER) Long userId,
                                                 @RequestParam(defaultValue = "ALL") String state,
                                                 @RequestParam(defaultValue = "0") Integer from,
                                                 @RequestParam(defaultValue = "20") Integer size) {
        try {
            BookingState.valueOf(state);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Unknown state: " + state));
        }
        if (from < 0 || size <= 0) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Invalid pagination parameters"));
        }
        return bookingClient.getBookings(userId, state, from, size);
    }

    @GetMapping("/owner")
    public ResponseEntity<Object> getAllByOwner(@RequestHeader(HEADER) Long userId,
                                                @RequestParam(defaultValue = "ALL") String state,
                                                @RequestParam(defaultValue = "0") Integer from,
                                                @RequestParam(defaultValue = "20") Integer size) {
        try {
            BookingState.valueOf(state);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Unknown state: " + state));
        }
        if (from < 0 || size <= 0) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Invalid pagination parameters"));
        }
        return bookingClient.getBookingsByOwner(userId, state, from, size);
    }
}
