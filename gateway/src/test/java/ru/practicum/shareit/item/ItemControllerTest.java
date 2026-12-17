package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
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
    @MockBean
    private ItemClient itemClient;

    @Test
    void createShouldForwardAndReturnResponse() throws Exception {
        when(itemClient.create(eq(1L), any())).thenReturn(ResponseEntity.ok(Map.of("id", 1, "name", "Drill")));

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Drill\",\"description\":\"Power drill\",\"available\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Drill"));
    }

    @Test
    void createWithoutNameShouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Power drill\",\"available\":true}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateShouldForwardAndReturnResponse() throws Exception {
        when(itemClient.update(eq(1L), eq(1L), any())).thenReturn(ResponseEntity.ok(Map.of("id", 1, "name", "Screwdriver")));

        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Screwdriver\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Screwdriver"));
    }

    @Test
    void updateWithBlankNameShouldReturnBadRequest() throws Exception {
        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateWithBlankDescriptionShouldReturnBadRequest() throws Exception {
        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getByIdShouldForwardAndReturnResponse() throws Exception {
        when(itemClient.getById(1L, 1L)).thenReturn(ResponseEntity.ok(Map.of("id", 1, "name", "Drill")));

        mockMvc.perform(get("/items/1").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getByOwnerShouldForwardAndReturnResponse() throws Exception {
        when(itemClient.getByOwner(1L)).thenReturn(ResponseEntity.ok(java.util.List.of(Map.of("id", 1))));

        mockMvc.perform(get("/items").header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void searchShouldForwardAndReturnResponse() throws Exception {
        when(itemClient.search("drill")).thenReturn(ResponseEntity.ok(java.util.List.of(Map.of("id", 1))));

        mockMvc.perform(get("/items/search").param("text", "drill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void addCommentShouldForwardAndReturnResponse() throws Exception {
        when(itemClient.addComment(eq(1L), eq(1L), any()))
                .thenReturn(ResponseEntity.ok(Map.of("id", 1, "text", "Nice")));

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Nice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Nice"));
    }

    @Test
    void addCommentWithBlankTextShouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
