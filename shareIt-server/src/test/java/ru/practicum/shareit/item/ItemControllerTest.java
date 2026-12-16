package ru.practicum.shareit.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.CommentResponseDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemResponseDto;
import ru.practicum.shareit.item.dto.ItemWithBookingsDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private ItemService itemService;

    @Test
    void createShouldReturnItem() throws Exception {
        ItemDto request = new ItemDto(null, "Drill", "Power drill", true, null);
        when(itemService.create(eq(1L), any())).thenReturn(new ItemDto(1L, "Drill", "Power drill", true, null));

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Drill"));
    }

    @Test
    void updateShouldReturnUpdatedItem() throws Exception {
        ItemDto patch = new ItemDto();
        patch.setName("Screwdriver");
        when(itemService.update(eq(1L), eq(1L), any()))
                .thenReturn(new ItemDto(1L, "Screwdriver", "Power drill", true, null));

        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Screwdriver"));
    }

    @Test
    void getByIdShouldReturnItem() throws Exception {
        when(itemService.getById(eq(1L), eq(1L)))
                .thenReturn(ItemResponseDto.builder().id(1L).name("Drill").description("Power drill").available(true).build());

        mockMvc.perform(get("/items/1").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Drill"));
    }

    @Test
    void getByOwnerShouldReturnItems() throws Exception {
        when(itemService.getByOwner(1L))
                .thenReturn(List.of(ItemWithBookingsDto.builder().id(1L).name("Drill").build()));

        mockMvc.perform(get("/items").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Drill"));
    }

    @Test
    void searchShouldReturnItems() throws Exception {
        when(itemService.search("drill"))
                .thenReturn(List.of(new ItemDto(1L, "Drill", "Power drill", true, null)));

        mockMvc.perform(get("/items/search").param("text", "drill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Drill"));
    }

    @Test
    void addCommentShouldReturnComment() throws Exception {
        when(itemService.addComment(eq(1L), eq(1L), any()))
                .thenReturn(CommentResponseDto.builder().id(1L).text("Nice").authorName("Ivan").created(LocalDateTime.now()).build());

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CommentDto("Nice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Nice"))
                .andExpect(jsonPath("$.authorName").value("Ivan"));
    }

    @Test
    void createWithoutNameShouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"desc\",\"available\":true}"))
                .andExpect(status().isBadRequest());
    }
}
