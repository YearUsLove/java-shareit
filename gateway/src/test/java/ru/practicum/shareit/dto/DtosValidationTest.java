package ru.practicum.shareit.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserDto;

import static org.assertj.core.api.Assertions.assertThat;

class DtosValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void userWithInvalidEmailShouldHaveViolation() {
        var violations = validator.validate(new UserDto(null, "Ivan", "bad"));

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("email"));
    }

    @Test
    void userWithBlankNameShouldHaveViolation() {
        var violations = validator.validate(new UserDto(null, " ", "ivan@example.com"));

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("name"));
    }

    @Test
    void itemWithBlankNameShouldHaveViolation() {
        ItemDto dto = new ItemDto();
        dto.setDescription("desc");
        dto.setAvailable(true);

        var violations = validator.validate(dto);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("name"));
    }

    @Test
    void requestWithBlankDescriptionShouldHaveViolation() {
        var violations = validator.validate(new ItemRequestDto(""));

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    void validUserShouldHaveNoViolations() {
        assertThat(validator.validate(new UserDto(null, "Ivan", "ivan@example.com"))).isEmpty();
    }
}
