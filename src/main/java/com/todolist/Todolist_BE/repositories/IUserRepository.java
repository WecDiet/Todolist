package com.todolist.Todolist_BE.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.todolist.Todolist_BE.models.User;

public interface IUserRepository extends JpaRepository<User, UUID> {
    @Query("select u from User u where u.email = :email")
    Optional<User> findByEmail(@Param("email") String email);

    @Query("select u from User u where u.username = :username")
    Optional<User> findByUsername(@Param("username") String userName);

    boolean existsByUsername(String username);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    
    // /** username không unique nên trả về danh sách, người gọi lấy phần tử đầu. */
    // @Query("select u from User u where u.username = :username order by u.createdAt asc")
    // List<User> findAllByUsername(@Param("username") String username);
}
