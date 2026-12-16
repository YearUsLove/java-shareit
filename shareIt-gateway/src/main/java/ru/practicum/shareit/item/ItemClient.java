package ru.practicum.shareit.item;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.client.BaseClient;

@Service
public class ItemClient extends BaseClient {
    private static final String API_PREFIX = "/items";

    @Autowired
    public ItemClient(RestTemplate restTemplate,
                      @Value("${shareit-server.url}") String serverUrl) {
        super(restTemplate, serverUrl);
    }

    public ResponseEntity<Object> create(Long userId, Object dto) {
        return post(API_PREFIX, userId, dto);
    }

    public ResponseEntity<Object> update(Long userId, Long itemId, Object dto) {
        return patch(API_PREFIX + "/" + itemId, userId, dto);
    }

    public ResponseEntity<Object> getById(Long itemId, Long userId) {
        return get(API_PREFIX + "/" + itemId, userId);
    }

    public ResponseEntity<Object> getByOwner(Long userId) {
        return get(API_PREFIX, userId);
    }

    public ResponseEntity<Object> search(String text) {
        return get(API_PREFIX + "/search?text=" + text, null);
    }

    public ResponseEntity<Object> addComment(Long userId, Long itemId, Object dto) {
        return post(API_PREFIX + "/" + itemId + "/comment", userId, dto);
    }
}
