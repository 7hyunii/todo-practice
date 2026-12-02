package me.seonghyeon.todopractice.controller;

import me.seonghyeon.todopractice.dto.TodoResponse;
import me.seonghyeon.todopractice.dto.TodoSaveRequest;
import me.seonghyeon.todopractice.exception.TodoNotFoundException;
import me.seonghyeon.todopractice.service.TodoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoApiController.class)
public class TodoApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TodoService todoService;

    @DisplayName("할 일 등록 요청 - 201, 등록된 할 일 정보 반환")
    @Test
    void addTodosTest() throws Exception {
        // given
        TodoSaveRequest request = new TodoSaveRequest("자바 공부", "컬렉션 복습하기");
        TodoResponse response = new TodoResponse(1L, "자바 공부", "컬렉션 복습하기", false);

        given(todoService.save(request))
                .willReturn(response);
        // when & then
        mockMvc.perform(post("/todos")
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("자바 공부"))
                .andExpect(jsonPath("$.description").value("컬렉션 복습하기"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @DisplayName("할 일 목록 전체 조회 요청 - 200, 등록된 할 일 목록 반환")
    @Test
    void getTodosTest() throws Exception {
        // given
        TodoResponse response1 = new TodoResponse(1L, "자바 공부", "컬렉션 복습하기", false);
        TodoResponse response2 = new TodoResponse(2L, "운동", "", true);

        given(todoService.findAll())
                .willReturn(List.of(response1, response2));
        // when & then
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(contains(1, 2)))
                .andExpect(jsonPath("$[*].title").value(contains("자바 공부", "운동")))
                .andExpect(jsonPath("$[*].description").value(contains("컬렉션 복습하기", "")))
                .andExpect(jsonPath("$[*].completed").value(contains(false, true)));
    }

    @DisplayName("할 일 개별 조회 요청 - 200, 해당 할 일 반환")
    @Test
    void getTodoByIdTest() throws Exception {
        // given
        Long todoId = 1L;
        TodoResponse response = new TodoResponse(todoId, "자바 공부", "컬렉션 복습하기", false);

        given(todoService.findById(todoId))
                .willReturn(response);

        // when & then
        mockMvc.perform(get("/todos/{id}", todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoId))
                .andExpect(jsonPath("$.title").value("자바 공부"))
                .andExpect(jsonPath("$.description").value("컬렉션 복습하기"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @DisplayName("할 일 수정 요청 - 200, 수정된 할 일 정보 반환")
    @Test
    void updateTodoByIdTest() throws Exception {
        // given
        Long todoId = 1L;
        TodoSaveRequest request = new TodoSaveRequest("하네스 엔지니어링 공부", "Codex 공식 문서 정리하기");
        TodoResponse response = new TodoResponse(todoId, "하네스 엔지니어링 공부", "Codex 공식 문서 정리하기", false);

        given(todoService.update(todoId, request))
                .willReturn(response);
        // when & then
        mockMvc.perform(put("/todos/{id}", todoId)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoId))
                .andExpect(jsonPath("$.title").value("하네스 엔지니어링 공부"))
                .andExpect(jsonPath("$.description").value("Codex 공식 문서 정리하기"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @DisplayName("할 일 완료 상태 변경 요청 - 200, 수정된 할 일 정보 반환")
    @Test
    void toggleCompletedByIdTest() throws Exception {
        // given
        Long todoId = 1L;
        TodoResponse response = new TodoResponse(todoId, "하네스 엔지니어링 공부", "Codex 공식 문서 정리하기", true);

        given(todoService.toggleCompleted(todoId))
                .willReturn(response);
        // when & then
        mockMvc.perform(post("/todos/{id}/completed", todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoId))
                .andExpect(jsonPath("$.title").value("하네스 엔지니어링 공부"))
                .andExpect(jsonPath("$.description").value("Codex 공식 문서 정리하기"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @DisplayName("할 일 삭제 요청 - 200")
    @Test
    void deleteTodoByIdTest() throws Exception {
        // given
        Long todoId = 1L;

        // when & then
        mockMvc.perform(delete("/todos/{id}", todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("할 일이 삭제되었습니다."));

        verify(todoService).deleteById(todoId);
    }

    @DisplayName("제목이 빈 할 일 등록 요청 - 400, 검증 오류 반환")
    @Test
    void addTodoWithBlankTitleTest() throws Exception {
        // given
        TodoSaveRequest request = new TodoSaveRequest("", "1시간 러닝");
        // when & then
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("제목은 필수입니다."));

        verifyNoInteractions(todoService);
    }

    @DisplayName("존재하지 않는 할 일 개별 조회 요청 - 404, 조회 오류 반환")
    @Test
    void getTodoByMissingIdTest() throws Exception {
        // given
        Long todoId = 1L;

        given(todoService.findById(todoId))
                .willThrow(new TodoNotFoundException());
        // when & then
        mockMvc.perform(get("/todos/{id}", todoId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TODO_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("할 일을 찾을 수 없습니다."));
    }

}
