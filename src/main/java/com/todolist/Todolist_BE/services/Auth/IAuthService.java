package com.todolist.Todolist_BE.services.Auth;

import com.todolist.Todolist_BE.requests.UserRequest.RegisterAccount;

public interface IAuthService {
    boolean RegisterCustomer(RegisterAccount request);
}
