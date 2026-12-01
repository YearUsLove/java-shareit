package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final UserService userService;

    @Override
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
        return ItemMapper.toItemDto(itemRepository.save(item));
    }

    @Override
    public ItemDto update(Long userId, Long itemId, ItemDto dto) {
        userService.getEntity(userId);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item with id " + itemId + " not found"));

        if (!item.getOwner().getId().equals(userId)) {
            throw new NotFoundException("Item with id " + itemId + " not found for user " + userId);
        }

        // 1) Сначала валидация — до любых мутаций
        if (dto.getName() != null && dto.getName().isBlank()) {
            throw new ValidationException("Name cannot be blank");
        }
        if (dto.getDescription() != null && dto.getDescription().isBlank()) {
            throw new ValidationException("Description cannot be blank");
        }

        // 2) Только после успешной валидации — применяем изменения
        if (dto.getName() != null) {
            item.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            item.setDescription(dto.getDescription());
        }
        if (dto.getAvailable() != null) {
            item.setAvailable(dto.getAvailable());
        }
        return ItemMapper.toItemDto(itemRepository.update(item));
    }

    @Override
    public ItemDto getById(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item with id " + itemId + " not found"));
        return ItemMapper.toItemDto(item);
    }

    @Override
    public List<ItemDto> getByOwner(Long userId) {
        userService.getEntity(userId);
        return itemRepository.findAllByOwnerId(userId).stream()
                .map(ItemMapper::toItemDto)
                .toList();
    }

    @Override
    public List<ItemDto> search(String text) {
        return itemRepository.search(text).stream()
                .map(ItemMapper::toItemDto)
                .toList();
    }
}
