package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.model.Status;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemResponseDto;
import ru.practicum.shareit.item.dto.ItemWithBookingsDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.ItemRequestService;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemServiceImplIntegrationTest {

    @Autowired
    private ItemService itemService;
    @Autowired
    private UserService userService;
    @Autowired
    private ItemRequestService requestService;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private ItemRepository itemRepository;

    private ItemDto itemDto(String name, String description, Boolean available) {
        ItemDto dto = new ItemDto();
        dto.setName(name);
        dto.setDescription(description);
        dto.setAvailable(available);
        return dto;
    }

    @Test
    void createShouldPersistItem() {
        Long ownerId = userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId();

        ItemDto created = itemService.create(ownerId, itemDto("Drill", "Power drill", true));

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Drill");
        assertThat(created.getAvailable()).isTrue();
    }

    @Test
    void createWithRequestIdShouldLinkRequest() {
        Long requestorId = userService.create(new ru.practicum.shareit.user.UserDto(null, "Req", "req@example.com")).getId();
        Long ownerId = userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId();
        ItemRequestDto requestDto = new ItemRequestDto();
        requestDto.setDescription("Need a drill");
        Long requestId = requestService.create(requestorId, requestDto).getId();

        ItemDto dto = itemDto("Drill", "Power drill", true);
        dto.setRequestId(requestId);
        ItemDto created = itemService.create(ownerId, dto);

        assertThat(created.getRequestId()).isEqualTo(requestId);
    }

    @Test
    void updateShouldModifyFields() {
        Long ownerId = userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId();
        Long itemId = itemService.create(ownerId, itemDto("Drill", "Power drill", true)).getId();

        ItemDto patch = new ItemDto();
        patch.setName("Screwdriver");
        ItemDto updated = itemService.update(ownerId, itemId, patch);

        assertThat(updated.getName()).isEqualTo("Screwdriver");
        assertThat(updated.getDescription()).isEqualTo("Power drill");
    }

    @Test
    void getByIdShouldShowBookingsOnlyToOwner() {
        User owner = userService.getEntity(userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId());
        User booker = userService.getEntity(userService.create(new ru.practicum.shareit.user.UserDto(null, "Booker", "booker@example.com")).getId());
        Item item = itemRepository.findById(itemService.create(owner.getId(), itemDto("Drill", "Power drill", true)).getId()).orElseThrow();

        LocalDateTime now = LocalDateTime.now();
        Booking booking = bookingRepository.save(new Booking(null, now.minusHours(2), now.minusHours(1), item, booker, Status.APPROVED));

        ItemResponseDto ownerView = itemService.getById(item.getId(), owner.getId());
        assertThat(ownerView.getLastBooking()).isNotNull();
        assertThat(ownerView.getLastBooking().getId()).isEqualTo(booking.getId());
        assertThat(ownerView.getLastBooking().getBookerId()).isEqualTo(booker.getId());

        ItemResponseDto bookerView = itemService.getById(item.getId(), booker.getId());
        assertThat(bookerView.getLastBooking()).isNull();
        assertThat(bookerView.getNextBooking()).isNull();
    }

    @Test
    void getByOwnerShouldReturnItemsSortedById() {
        Long ownerId = userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId();
        itemService.create(ownerId, itemDto("First", "First item", true));
        itemService.create(ownerId, itemDto("Second", "Second item", true));

        List<ItemWithBookingsDto> items = itemService.getByOwner(ownerId);

        assertThat(items).hasSize(2);
        assertThat(items.get(0).getName()).isEqualTo("First");
        assertThat(items.get(1).getName()).isEqualTo("Second");
    }

    @Test
    void searchShouldBeCaseInsensitiveAndAvailableOnly() {
        Long ownerId = userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId();
        itemService.create(ownerId, itemDto("Дрель", "Аккумуляторная дрель", true));
        itemService.create(ownerId, itemDto("Дрель", "Недоступная дрель", false));

        List<ItemDto> found = itemService.search("дРеЛь");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getAvailable()).isTrue();
    }

    @Test
    void searchEmptyTextShouldReturnEmptyList() {
        Long ownerId = userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId();
        itemService.create(ownerId, itemDto("Дрель", "Аккумуляторная дрель", true));

        assertThat(itemService.search("")).isEmpty();
    }

    @Test
    void addCommentShouldWorkAfterCompletedBooking() {
        User owner = userService.getEntity(userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId());
        User booker = userService.getEntity(userService.create(new ru.practicum.shareit.user.UserDto(null, "Booker", "booker@example.com")).getId());
        Item item = itemRepository.findById(itemService.create(owner.getId(), itemDto("Drill", "Power drill", true)).getId()).orElseThrow();

        LocalDateTime now = LocalDateTime.now();
        bookingRepository.save(new Booking(null, now.minusHours(2), now.minusHours(1), item, booker, Status.APPROVED));

        var comment = itemService.addComment(booker.getId(), item.getId(), new CommentDto("Great drill"));

        assertThat(comment.getText()).isEqualTo("Great drill");
        assertThat(comment.getAuthorName()).isEqualTo(booker.getName());
    }

    @Test
    void addCommentWithoutCompletedBookingShouldThrow() {
        User owner = userService.getEntity(userService.create(new ru.practicum.shareit.user.UserDto(null, "Owner", "owner@example.com")).getId());
        User stranger = userService.getEntity(userService.create(new ru.practicum.shareit.user.UserDto(null, "Stranger", "stranger@example.com")).getId());
        Item item = itemRepository.findById(itemService.create(owner.getId(), itemDto("Drill", "Power drill", true)).getId()).orElseThrow();

        assertThatThrownBy(() -> itemService.addComment(stranger.getId(), item.getId(), new CommentDto("Nice")))
                .isInstanceOf(ValidationException.class);
    }
}
