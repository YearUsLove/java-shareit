package ru.practicum.shareit.dto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.user.UserDto;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class UserDtoJsonTest {

    @Autowired
    private JacksonTester<UserDto> json;

    @Test
    void shouldDeserializeUser() throws Exception {
        String body = "{\"id\":1,\"name\":\"Ivan\",\"email\":\"ivan@example.com\"}";

        UserDto dto = json.parseObject(body);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Ivan");
        assertThat(dto.getEmail()).isEqualTo("ivan@example.com");
    }

    @Test
    void shouldSerializeUser() throws Exception {
        UserDto dto = new UserDto(1L, "Ivan", "ivan@example.com");

        String body = json.write(dto).getJson();

        assertThat(body).contains("\"name\":\"Ivan\"");
        assertThat(body).contains("\"email\":\"ivan@example.com\"");
    }
}
