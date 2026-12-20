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
public class TagRequest {
    @NotBlank(message = "Tên thẻ không được để trống")
    @Size(max = 100, message = "Tên tối đa 100 ký tự")
    private String name;
}
