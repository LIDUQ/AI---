package com.example.fund.account.domain.repository;

import com.example.fund.account.domain.model.User;

import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUsername(String username);

    User save(User user);
}
