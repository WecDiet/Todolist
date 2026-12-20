package com.todolist.Todolist_BE.responses;

import java.util.UUID;

import com.todolist.Todolist_BE.models.Subtask;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubtaskResponse {
    private UUID id;
    private String title;
    private boolean done;
    private Integer position;

    public static SubtaskResponse from(Subtask s) {
        return SubtaskResponse.builder()
                .id(s.getId())
                .title(s.getTitle())
                .done(s.isDone())
                .position(s.getPosition())
                .build();
    }
}
