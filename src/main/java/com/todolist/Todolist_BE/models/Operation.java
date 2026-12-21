package com.todolist.Todolist_BE.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "operations")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Operation extends BaseEntity {
    @Column(nullable = false, unique = true, length = 50)
    private String name; // CREATE, READ, UPDATE, DELETE, APPROVE, EXPORT, IMPORT, CANCEL, RESTORE, TRANSFER, CHANGE, ADJUST, CONFIRM, RECEIVE
}
