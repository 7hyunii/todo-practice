package me.seonghyeon.todopractice.dto;

import me.seonghyeon.todopractice.domain.Todo;

public record TodoResponse (

    Long id,
    String title,
    String description,
    boolean completed
) {
    public static TodoResponse from(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.isCompleted()
        );
    }
}
