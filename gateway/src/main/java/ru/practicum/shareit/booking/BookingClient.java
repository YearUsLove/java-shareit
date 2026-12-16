package ru.practicum.shareit.booking;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.client.BaseClient;

@Service
public class BookingClient extends BaseClient {
    private static final String API_PREFIX = "/bookings";

    @Autowired
    public BookingClient(RestTemplate restTemplate,
                         @Value("${shareit-server.url}") String serverUrl) {
        super(restTemplate, serverUrl);
    }

    public ResponseEntity<Object> getBookings(long userId, String state, int from, int size) {
        return get(API_PREFIX + "?state=" + state + "&from=" + from + "&size=" + size, userId);
    }

    public ResponseEntity<Object> getBooking(long userId, Long bookingId) {
        return get(API_PREFIX + "/" + bookingId, userId);
    }

    public ResponseEntity<Object> create(long userId, Object bookingDto) {
        return post(API_PREFIX, userId, bookingDto);
    }

    public ResponseEntity<Object> approve(long userId, Long bookingId, boolean approved) {
        return patch(API_PREFIX + "/" + bookingId + "?approved=" + approved, userId, null);
    }

    public ResponseEntity<Object> getBookingsByOwner(long userId, String state, int from, int size) {
        return get(API_PREFIX + "/owner?state=" + state + "&from=" + from + "&size=" + size, userId);
    }
}
