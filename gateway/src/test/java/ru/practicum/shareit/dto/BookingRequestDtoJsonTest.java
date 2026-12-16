package ru.practicum.shareit.dto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class BookingRequestDtoJsonTest {

    @Autowired
    private JacksonTester<BookingRequestDto> json;

    @Test
    void shouldDeserializeIsoDates() throws Exception {
        String body = "{\"itemId\":1,\"start\":\"2026-12-17T10:00:00\",\"end\":\"2026-12-18T10:00:00\"}";

        BookingRequestDto dto = json.parseObject(body);

        assertThat(dto.getItemId()).isEqualTo(1L);
        assertThat(dto.getStart()).isEqualTo(LocalDateTime.of(2026, 12, 17, 10, 0));
        assertThat(dto.getEnd()).isEqualTo(LocalDateTime.of(2026, 12, 18, 10, 0));
    }

    @Test
    void shouldSerializeDatesAsIsoStrings() throws Exception {
        BookingRequestDto dto = new BookingRequestDto(
                1L,
                LocalDateTime.of(2026, 12, 17, 10, 0),
                LocalDateTime.of(2026, 12, 18, 10, 0));

        String body = json.write(dto).getJson();

        assertThat(body).contains("\"start\":\"2026-12-17T10:00:00\"");
        assertThat(body).contains("\"end\":\"2026-12-18T10:00:00\"");
    }
}
