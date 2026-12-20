package com.todolist.Todolist_BE.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubtaskRequest {

    @NotBlank(message = "Tên bước không được để trống")
    @Size(max = 255, message = "Tối đa 255 ký tự")
    private String title;

    private Boolean done;
    private Integer position;
}

