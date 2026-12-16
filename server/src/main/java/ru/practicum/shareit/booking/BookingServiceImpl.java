package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.*;
import ru.practicum.shareit.booking.model.Status;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    private static final Sort DESC_START = Sort.by(Sort.Direction.DESC, "start");

    @Override
    @Transactional
    public BookingResponseDto create(Long userId, BookingRequestDto dto) {
        User booker = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        Item item = itemRepository.findById(dto.getItemId())
                .orElseThrow(() -> new NotFoundException("Item " + dto.getItemId() + " not found"));

        if (dto.getStart() == null || dto.getEnd() == null) {
            throw new ValidationException("start/end required");
        }
        if (!dto.getStart().isBefore(dto.getEnd())) {
            throw new ValidationException("start must be before end");
        }
        if (dto.getStart().isBefore(LocalDateTime.now().minusSeconds(10))) {
            throw new ValidationException("start must be in the future");
        }
        if (!Boolean.TRUE.equals(item.getAvailable())) {
            throw new ValidationException("Item is not available");
        }
        if (item.getOwner().getId().equals(userId)) {
            throw new NotFoundException("Owner cannot book own item");
        }

        Booking b = new Booking(null, dto.getStart(), dto.getEnd(), item, booker, Status.WAITING);
        return toDto(bookingRepository.save(b));
    }

    @Override
    @Transactional
    public BookingResponseDto approve(Long userId, Long bookingId, boolean approved) {
        Booking b = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking " + bookingId + " not found"));
        if (!b.getItem().getOwner().getId().equals(userId)) {
            if (userRepository.existsById(userId)) {
                throw new NotFoundException("Booking " + bookingId + " not found");
            }
            throw new ForbiddenException("Only owner can approve");
        }
        if (b.getStatus() != Status.WAITING) {
            throw new ValidationException("Booking is not WAITING");
        }
        b.setStatus(approved ? Status.APPROVED : Status.REJECTED);
        return toDto(bookingRepository.save(b));
    }

    @Override
    public BookingResponseDto getById(Long userId, Long bookingId) {
        Booking b = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking " + bookingId + " not found"));
        if (!b.getBooker().getId().equals(userId) && !b.getItem().getOwner().getId().equals(userId)) {
            throw new NotFoundException("Booking " + bookingId + " not found");
        }
        return toDto(b);
    }

    @Override
    public List<BookingResponseDto> getAllByBooker(Long userId, BookingState state, Integer from, Integer size) {
        validatePagination(from, size);
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        LocalDateTime now = LocalDateTime.now();
        List<Booking> list = switch (state) {
            case ALL -> bookingRepository.findByBookerId(userId, DESC_START);
            case CURRENT -> bookingRepository.findByBookerIdAndStartIsBeforeAndEndIsAfter(userId, now, now, DESC_START);
            case PAST -> bookingRepository.findByBookerIdAndEndIsBefore(userId, now, DESC_START);
            case FUTURE -> bookingRepository.findByBookerIdAndStartIsAfter(userId, now, DESC_START);
            case WAITING -> bookingRepository.findByBookerIdAndStatus(userId, Status.WAITING, DESC_START);
            case REJECTED -> bookingRepository.findByBookerIdAndStatus(userId, Status.REJECTED, DESC_START);
        };
        return list.stream().skip(from).limit(size).map(this::toDto).toList();
    }

    @Override
    public List<BookingResponseDto> getAllByOwner(Long userId, BookingState state, Integer from, Integer size) {
        validatePagination(from, size);
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        LocalDateTime now = LocalDateTime.now();
        List<Booking> list = switch (state) {
            case ALL -> bookingRepository.findByItemOwnerId(userId, DESC_START);
            case CURRENT -> bookingRepository.findByItemOwnerIdAndStartIsBeforeAndEndIsAfter(userId, now, now, DESC_START);
            case PAST -> bookingRepository.findByItemOwnerIdAndEndIsBefore(userId, now, DESC_START);
            case FUTURE -> bookingRepository.findByItemOwnerIdAndStartIsAfter(userId, now, DESC_START);
            case WAITING -> bookingRepository.findByItemOwnerIdAndStatus(userId, Status.WAITING, DESC_START);
            case REJECTED -> bookingRepository.findByItemOwnerIdAndStatus(userId, Status.REJECTED, DESC_START);
        };
        return list.stream().skip(from).limit(size).map(this::toDto).toList();
    }

    private void validatePagination(Integer from, Integer size) {
        if (from == null || size == null || from < 0 || size <= 0) {
            throw new ValidationException("Invalid pagination parameters");
        }
    }

    private BookingResponseDto toDto(Booking b) {
        return BookingResponseDto.builder()
                .id(b.getId())
                .start(b.getStart())
                .end(b.getEnd())
                .status(b.getStatus())
                .item(new BookingResponseDto.ItemShort(b.getItem().getId(), b.getItem().getName()))
                .booker(new BookingResponseDto.UserShort(b.getBooker().getId(), b.getBooker().getName()))
                .build();
    }
}
