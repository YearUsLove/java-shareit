package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemRequestServiceImpl implements ItemRequestService {
    private final ItemRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Override
    @Transactional
    public ItemRequestDto create(Long userId, ItemRequestDto dto) {
        User requestor = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        ItemRequest req = ItemRequest.builder()
                .description(dto.getDescription())
                .requestor(requestor)
                .created(LocalDateTime.now())
                .build();
        return toDto(requestRepository.save(req));
    }

    @Override
    public List<ItemRequestDto> getByUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        return requestRepository.findAllByRequestorIdOrderByCreatedDesc(userId)
                .stream().map(this::toDto).toList();
    }

    @Override
    public List<ItemRequestDto> getAll(Long userId, Integer from, Integer size) {
        if (from == null || size == null || from < 0 || size <= 0) {
            throw new ValidationException("Invalid pagination parameters");
        }
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        return requestRepository.findAllByRequestorIdNotOrderByCreatedDesc(userId)
                .stream().skip(from).limit(size).map(this::toDto).toList();
    }

    @Override
    public ItemRequestDto getById(Long userId, Long requestId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        ItemRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request " + requestId + " not found"));
        return toDto(req);
    }

    private ItemRequestDto toDto(ItemRequest req) {
        var items = itemRepository.findAllByRequestId(req.getId()).stream()
                .map(i -> ItemRequestDto.ItemShortDto.builder()
                        .id(i.getId())
                        .name(i.getName())
                        .description(i.getDescription())
                        .available(i.getAvailable())
                        .requestId(req.getId())
                        .ownerId(i.getOwner().getId())
                        .build())
                .toList();
        return ItemRequestDto.builder()
                .id(req.getId())
                .description(req.getDescription())
                .created(req.getCreated())
                .items(items)
                .build();
    }
}
