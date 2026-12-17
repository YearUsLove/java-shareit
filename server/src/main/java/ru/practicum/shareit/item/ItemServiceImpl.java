package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.*;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final UserService userService;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;
    private final ru.practicum.shareit.request.ItemRequestRepository requestRepository;

    @Override
    @Transactional
    public ItemDto create(Long userId, ItemDto dto) {
        User owner = userService.getEntity(userId);
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new ValidationException("Name cannot be blank");
        }
        if (dto.getDescription() == null || dto.getDescription().isBlank()) {
            throw new ValidationException("Description cannot be blank");
        }
        if (dto.getAvailable() == null) {
            throw new ValidationException("Available cannot be null");
        }
        Item item = new Item(null, dto.getName(), dto.getDescription(),
                dto.getAvailable(), owner, null);
        if (dto.getRequestId() != null) {
            ru.practicum.shareit.request.model.ItemRequest req =
                    requestRepository.findById(dto.getRequestId())
                            .orElseThrow(() -> new NotFoundException(
                                    "Request " + dto.getRequestId() + " not found"));
            item.setRequest(req);
        }
        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    @Transactional
    public ItemDto update(Long userId, Long itemId, ItemDto dto) {
        userService.getEntity(userId);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item with id " + itemId + " not found"));

        if (!item.getOwner().getId().equals(userId)) {
            throw new NotFoundException("Item with id " + itemId + " not found for user " + userId);
        }

        if (dto.getName() != null && dto.getName().isBlank()) {
            throw new ValidationException("Name cannot be blank");
        }
        if (dto.getDescription() != null && dto.getDescription().isBlank()) {
            throw new ValidationException("Description cannot be blank");
        }

        if (dto.getName() != null) item.setName(dto.getName());
        if (dto.getDescription() != null) item.setDescription(dto.getDescription());
        if (dto.getAvailable() != null) item.setAvailable(dto.getAvailable());
        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    public ItemResponseDto getById(Long itemId, Long userId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item with id " + itemId + " not found"));
        boolean isOwner = userId != null && item.getOwner().getId().equals(userId);
        LocalDateTime now = LocalDateTime.now();
        List<Booking> last = isOwner ? bookingRepository.findLastBooking(itemId, now) : List.of();
        List<Booking> next = isOwner ? bookingRepository.findNextBooking(itemId, now) : List.of();
        return ItemResponseDto.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .available(item.getAvailable())
                .lastBooking(last.isEmpty() ? null :
                        new BookingShortDto(last.get(0).getId(), last.get(0).getBooker().getId(),
                                last.get(0).getStart(), last.get(0).getEnd()))
                .nextBooking(next.isEmpty() ? null :
                        new BookingShortDto(next.get(0).getId(), next.get(0).getBooker().getId(),
                                next.get(0).getStart(), next.get(0).getEnd()))
                .comments(toComments(commentRepository.findAllByItemId(itemId)))
                .build();
    }

    @Override
    public List<ItemWithBookingsDto> getByOwner(Long userId) {
        userService.getEntity(userId);
        LocalDateTime now = LocalDateTime.now();
        return itemRepository.findAllByOwnerIdOrderByIdAsc(userId).stream().map(item -> {
            List<Booking> last = bookingRepository.findLastBooking(item.getId(), now);
            List<Booking> next = bookingRepository.findNextBooking(item.getId(), now);
            return ItemWithBookingsDto.builder()
                    .id(item.getId())
                    .name(item.getName())
                    .description(item.getDescription())
                    .available(item.getAvailable())
                    .lastBooking(last.isEmpty() ? null :
                            new BookingShortDto(last.get(0).getId(), last.get(0).getBooker().getId(),
                                    last.get(0).getStart(), last.get(0).getEnd()))
                    .nextBooking(next.isEmpty() ? null :
                            new BookingShortDto(next.get(0).getId(), next.get(0).getBooker().getId(),
                                    next.get(0).getStart(), next.get(0).getEnd()))
                    .comments(toComments(commentRepository.findAllByItemId(item.getId())))
                    .build();
        }).toList();
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text == null || text.isBlank()) return List.of();
        return itemRepository.search(text).stream()
                .map(ItemMapper::toItemDto)
                .toList();
    }

    @Override
    @Transactional
    public CommentResponseDto addComment(Long userId, Long itemId, CommentDto dto) {
        if (dto.getText() == null || dto.getText().isBlank()) {
            throw new ValidationException("Comment text cannot be blank");
        }
        User author = userService.getEntity(userId);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item with id " + itemId + " not found"));

        boolean hadCompletedBooking = bookingRepository.existsCompletedBooking(
                itemId, userId, LocalDateTime.now());
        if (!hadCompletedBooking) {
            throw new ValidationException("User did not book this item");
        }

        Comment comment = new Comment(null, dto.getText(), item, author, LocalDateTime.now());
        Comment saved = commentRepository.save(comment);
        return CommentResponseDto.builder()
                .id(saved.getId())
                .text(saved.getText())
                .authorName(saved.getAuthor().getName())
                .created(saved.getCreated())
                .build();
    }

    private List<CommentResponseDto> toComments(List<Comment> list) {
        return list.stream().map(c -> CommentResponseDto.builder()
                .id(c.getId())
                .text(c.getText())
                .authorName(c.getAuthor().getName())
                .created(c.getCreated())
                .build()).toList();
    }
}
