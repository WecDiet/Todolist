package com.todolist.Todolist_BE.responses;

import java.util.UUID;

import com.todolist.Todolist_BE.models.Tag;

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
public class TagResponse {

    private UUID id;
    private String name;

    public static TagResponse from(Tag t) {
        return TagResponse.builder()
                .id(t.getId())
                .name(t.getName())
                .build();
    }
}
