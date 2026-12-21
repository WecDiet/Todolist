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
@Table(name = "security_objects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SecurityObject extends BaseEntity {
    @Column(nullable = false, unique = true, length = 100)
    private String name; // USER, PRODUCT, VOUCHER, INVOICE
}
