package me.seonghyeon.todopractice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import me.seonghyeon.todopractice.domain.Todo;

@Builder
public record TodoSaveRequest (

    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 30, message = "제목은 1~30자로 입력해야 합니다.")
    String title,

    @Size(max = 1000, message = "설명은 최대 1000자까지 입력할 수 있습니다")
    String description
) {
    public Todo toEntity() {
        return Todo.builder()
                .title(title)
                .description(description)
                .build();
    }
}
