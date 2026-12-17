package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.*;

import java.util.List;

public interface ItemService {

    ItemDto create(Long userId, ItemDto dto);

    ItemDto update(Long userId, Long itemId, ItemDto dto);

    ItemResponseDto getById(Long itemId, Long userId);

    List<ItemWithBookingsDto> getByOwner(Long userId);

    List<ItemDto> search(String text);

    CommentResponseDto addComment(Long userId, Long itemId, CommentDto dto);
}
