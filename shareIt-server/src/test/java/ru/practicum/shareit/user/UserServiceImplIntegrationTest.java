package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceImplIntegrationTest {

    @Autowired
    private UserService userService;

    @Test
    void createShouldPersistUserAndReturnDto() {
        UserDto created = userService.create(new UserDto(null, "Ivan", "ivan@example.com"));

        assertThat(created.getId()).isNotNull();
        UserDto found = userService.getById(created.getId());
        assertThat(found.getName()).isEqualTo("Ivan");
        assertThat(found.getEmail()).isEqualTo("ivan@example.com");
    }

    @Test
    void createDuplicateEmailShouldThrowConflict() {
        userService.create(new UserDto(null, "First", "dup@example.com"));

        assertThatThrownBy(() -> userService.create(new UserDto(null, "Second", "dup@example.com")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void updateShouldModifyNameAndEmail() {
        Long id = userService.create(new UserDto(null, "Old", "old@example.com")).getId();

        UserDto updated = userService.update(id, new UserUpdateDto("New", "new@example.com"));

        assertThat(updated.getName()).isEqualTo("New");
        assertThat(updated.getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void getByIdShouldThrowNotFoundWhenMissing() {
        assertThatThrownBy(() -> userService.getById(999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllShouldReturnAllUsers() {
        userService.create(new UserDto(null, "A", "a@example.com"));
        userService.create(new UserDto(null, "B", "b@example.com"));

        assertThat(userService.getAll()).hasSize(2);
    }

    @Test
    void deleteShouldRemoveUser() {
        Long id = userService.create(new UserDto(null, "Del", "del@example.com")).getId();

        userService.delete(id);

        assertThatThrownBy(() -> userService.getById(id))
                .isInstanceOf(NotFoundException.class);
    }
}
