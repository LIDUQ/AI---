package com.example.fund.account.domain.repository;

import com.example.fund.account.domain.model.AccountBook;

import java.util.List;
import java.util.Optional;

public interface AccountBookRepository {

    List<AccountBook> findByUserId(Long userId);

    Optional<AccountBook> findById(Long id);

    AccountBook save(AccountBook accountBook);

    void deleteById(Long id);
}
