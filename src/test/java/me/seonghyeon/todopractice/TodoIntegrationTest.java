package me.seonghyeon.todopractice;

import me.seonghyeon.todopractice.dto.TodoSaveRequest;
import me.seonghyeon.todopractice.repository.TodoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TodoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TodoRepository todoRepository;

    @AfterEach
    void cleanUp() {
        todoRepository.deleteAll();
    }

    @Test
    @DisplayName("할 일 등록 후 발급된 ID로 조회")
    void registerAndFindTodoTest() throws Exception {
        // given
        TodoSaveRequest request = TodoSaveRequest.builder()
                .title("자바 공부")
                .description("컬렉션 복습하기")
                .build();
        // when
        MvcResult result = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        Long todoId = objectMapper.readTree(body).required("id").asLong();
        // then
        mockMvc.perform(get("/todos/{id}", todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoId))
                .andExpect(jsonPath("$.title").value(request.title()))
                .andExpect(jsonPath("$.description").value(request.description()))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    @DisplayName("완료된 할 일의 제목·설명 수정 후 완료 상태 유지")
    void updateCompletedTodoAndFindTodoTest() throws Exception {
        // given
        TodoSaveRequest request = TodoSaveRequest.builder()
                .title("자바 공부")
                .description("컬렉션 복습하기")
                .build();

        MvcResult result = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        Long todoId = objectMapper.readTree(body).required("id").asLong();

        mockMvc.perform(post("/todos/{id}/completed", todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        TodoSaveRequest updateRequest = TodoSaveRequest.builder()
                .title("하네스 엔지니어링 공부")
                .description("Codex 공식 문서 정리하기")
                .build();
        // when
        mockMvc.perform(put("/todos/{id}", todoId)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk());
        // then
        mockMvc.perform(get("/todos/{id}", todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoId))
                .andExpect(jsonPath("$.title").value(updateRequest.title()))
                .andExpect(jsonPath("$.description").value(updateRequest.description()))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    @DisplayName("할 일 삭제 후 동일 ID 조회 시 404 응답")
    void deleteAndFindTodoTest() throws Exception {
        // given
        TodoSaveRequest request = TodoSaveRequest.builder()
                .title("자바 공부")
                .description("컬렉션 복습하기")
                .build();

        MvcResult result = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        Long todoId = objectMapper.readTree(body).required("id").asLong();
        // when
        mockMvc.perform(delete("/todos/{id}", todoId))
                .andExpect(status().isOk());
        // then
        mockMvc.perform(get("/todos/{id}", todoId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TODO_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("할 일을 찾을 수 없습니다."));
    }
}
