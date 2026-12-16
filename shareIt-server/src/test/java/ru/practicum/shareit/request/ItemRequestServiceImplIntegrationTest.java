package ru.practicum.shareit.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;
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
class ItemRequestServiceImplIntegrationTest {

    @Autowired
    private ItemRequestService requestService;
    @Autowired
    private ItemRequestRepository requestRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private ItemService itemService;

    private User createUser(String name, String email) {
        return userService.getEntity(userService.create(new UserDto(null, name, email)).getId());
    }

    private ItemRequestDto requestDto(String description) {
        ItemRequestDto dto = new ItemRequestDto();
        dto.setDescription(description);
        return dto;
    }

    @Test
    void createShouldPersistRequest() {
        User user = createUser("Req", "req@example.com");

        ItemRequestDto created = requestService.create(user.getId(), requestDto("Need a drill"));

        assertThat(created.getId()).isNotNull();
        assertThat(created.getDescription()).isEqualTo("Need a drill");
        assertThat(created.getCreated()).isNotNull();
    }

    @Test
    void createByMissingUserShouldThrowNotFound() {
        assertThatThrownBy(() -> requestService.create(999L, requestDto("Need a drill")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getByUserShouldReturnOwnRequestsNewestFirst() {
        User user = createUser("Req", "req@example.com");
        LocalDateTime now = LocalDateTime.now();
        requestRepository.save(ItemRequest.builder().description("old").requestor(user).created(now.minusMinutes(10)).build());
        requestRepository.save(ItemRequest.builder().description("new").requestor(user).created(now.minusMinutes(1)).build());

        List<ItemRequestDto> requests = requestService.getByUser(user.getId());

        assertThat(requests).hasSize(2);
        assertThat(requests.get(0).getDescription()).isEqualTo("new");
        assertThat(requests.get(1).getDescription()).isEqualTo("old");
    }

    @Test
    void getAllShouldReturnOnlyRequestsOfOtherUsers() {
        User user1 = createUser("First", "first@example.com");
        User user2 = createUser("Second", "second@example.com");
        requestService.create(user1.getId(), requestDto("Mine"));
        requestService.create(user2.getId(), requestDto("Theirs one"));
        requestService.create(user2.getId(), requestDto("Theirs two"));

        List<ItemRequestDto> others = requestService.getAll(user1.getId(), 0, 20);

        assertThat(others).hasSize(2);
        assertThat(others).allMatch(r -> !r.getDescription().equals("Mine"));
    }

    @Test
    void getAllShouldRespectPagination() {
        User user1 = createUser("First", "first@example.com");
        User user2 = createUser("Second", "second@example.com");
        requestService.create(user1.getId(), requestDto("Mine"));
        requestService.create(user2.getId(), requestDto("A"));
        requestService.create(user2.getId(), requestDto("B"));
        requestService.create(user2.getId(), requestDto("C"));

        assertThat(requestService.getAll(user1.getId(), 0, 2)).hasSize(2);
        assertThat(requestService.getAll(user1.getId(), 2, 2)).hasSize(1);
    }

    @Test
    void getByIdShouldReturnRequestWithItems() {
        User requestor = createUser("Req", "req@example.com");
        User owner = createUser("Owner", "owner@example.com");
        Long requestId = requestService.create(requestor.getId(), requestDto("Need a drill")).getId();

        ItemDto itemDto = new ItemDto();
        itemDto.setName("Drill");
        itemDto.setDescription("Power drill");
        itemDto.setAvailable(true);
        itemDto.setRequestId(requestId);
        ItemDto item = itemService.create(owner.getId(), itemDto);

        ItemRequestDto request = requestService.getById(requestor.getId(), requestId);

        assertThat(request.getItems()).hasSize(1);
        ItemRequestDto.ItemShortDto shortItem = request.getItems().get(0);
        assertThat(shortItem.getId()).isEqualTo(item.getId());
        assertThat(shortItem.getName()).isEqualTo("Drill");
        assertThat(shortItem.getDescription()).isEqualTo("Power drill");
        assertThat(shortItem.getAvailable()).isTrue();
        assertThat(shortItem.getRequestId()).isEqualTo(requestId);
    }

    @Test
    void getByIdMissingShouldThrowNotFound() {
        User user = createUser("Req", "req@example.com");

        assertThatThrownBy(() -> requestService.getById(user.getId(), 999L))
                .isInstanceOf(NotFoundException.class);
    }
}
