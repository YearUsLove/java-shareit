package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.booking.dto.BookingResponseDto;
import ru.practicum.shareit.booking.dto.BookingState;
import ru.practicum.shareit.booking.model.Status;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookingServiceImplIntegrationTest {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private UserService userService;
    @Autowired
    private ItemService itemService;
    @Autowired
    private ItemRepository itemRepository;

    private User createUser(String name, String email) {
        return userService.getEntity(userService.create(new UserDto(null, name, email)).getId());
    }

    private Item createItem(User owner, String name, boolean available) {
        ItemDto dto = new ItemDto();
        dto.setName(name);
        dto.setDescription(name + " description");
        dto.setAvailable(available);
        return itemRepository.findById(itemService.create(owner.getId(), dto).getId()).orElseThrow();
    }

    @Test
    void createShouldReturnWaitingBooking() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);

        LocalDateTime now = LocalDateTime.now();
        BookingResponseDto booking = bookingService.create(booker.getId(),
                new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2)));

        assertThat(booking.getId()).isNotNull();
        assertThat(booking.getStatus()).isEqualTo(Status.WAITING);
        assertThat(booking.getBooker().getId()).isEqualTo(booker.getId());
    }

    @Test
    void createByOwnerShouldThrowNotFound() {
        User owner = createUser("Owner", "owner@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();

        assertThatThrownBy(() -> bookingService.create(owner.getId(),
                new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2))))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createWithPastStartShouldThrowValidation() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();

        assertThatThrownBy(() -> bookingService.create(booker.getId(),
                new BookingRequestDto(item.getId(), now.minusDays(1), now.plusDays(1))))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void createForUnavailableItemShouldThrowValidation() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", false);
        LocalDateTime now = LocalDateTime.now();

        assertThatThrownBy(() -> bookingService.create(booker.getId(),
                new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2))))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void approveByOwnerShouldSetApproved() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();
        Long bookingId = bookingService.create(booker.getId(),
                new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2))).getId();

        BookingResponseDto approved = bookingService.approve(owner.getId(), bookingId, true);

        assertThat(approved.getStatus()).isEqualTo(Status.APPROVED);
    }

    @Test
    void approveByNonOwnerShouldThrowNotFound() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();
        Long bookingId = bookingService.create(booker.getId(),
                new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2))).getId();

        assertThatThrownBy(() -> bookingService.approve(booker.getId(), bookingId, true))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void approveTwiceShouldThrowValidation() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();
        Long bookingId = bookingService.create(booker.getId(),
                new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2))).getId();
        bookingService.approve(owner.getId(), bookingId, true);

        assertThatThrownBy(() -> bookingService.approve(owner.getId(), bookingId, true))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void getByIdByBookerShouldReturnBooking() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();
        Long bookingId = bookingService.create(booker.getId(),
                new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2))).getId();

        BookingResponseDto found = bookingService.getById(booker.getId(), bookingId);

        assertThat(found.getId()).isEqualTo(bookingId);
    }

    @Test
    void getByIdByStrangerShouldThrowNotFound() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        User stranger = createUser("Stranger", "stranger@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();
        Long bookingId = bookingService.create(booker.getId(),
                new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2))).getId();

        assertThatThrownBy(() -> bookingService.getById(stranger.getId(), bookingId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllByBookerShouldRespectPagination() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();
        bookingService.create(booker.getId(), new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2)));
        bookingService.create(booker.getId(), new BookingRequestDto(item.getId(), now.plusDays(3), now.plusDays(4)));

        List<BookingResponseDto> page = bookingService.getAllByBooker(booker.getId(), BookingState.ALL, 0, 1);

        assertThat(page).hasSize(1);
        assertThat(bookingService.getAllByBooker(booker.getId(), BookingState.ALL, 1, 1)).hasSize(1);
    }

    @Test
    void getAllByOwnerShouldRespectPagination() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();
        bookingService.create(booker.getId(), new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2)));
        bookingService.create(booker.getId(), new BookingRequestDto(item.getId(), now.plusDays(3), now.plusDays(4)));

        assertThat(bookingService.getAllByOwner(owner.getId(), BookingState.ALL, 0, 1)).hasSize(1);
        assertThat(bookingService.getAllByOwner(owner.getId(), BookingState.ALL, 1, 1)).hasSize(1);
    }

    @Test
    void getAllByBookerShouldThrowOnInvalidPagination() {
        User owner = createUser("Owner", "owner@example.com");
        User booker = createUser("Booker", "booker@example.com");
        Item item = createItem(owner, "Drill", true);
        LocalDateTime now = LocalDateTime.now();
        bookingService.create(booker.getId(), new BookingRequestDto(item.getId(), now.plusDays(1), now.plusDays(2)));

        assertThatThrownBy(() -> bookingService.getAllByBooker(booker.getId(), BookingState.ALL, -1, 20))
                .isInstanceOf(ValidationException.class);
    }
}
