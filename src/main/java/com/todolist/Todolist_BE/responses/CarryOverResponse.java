package com.todolist.Todolist_BE.responses;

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
public class CarryOverResponse {

    /** Số việc đã chuyển sang kế hoạch mới. */
    private int moved;
}

