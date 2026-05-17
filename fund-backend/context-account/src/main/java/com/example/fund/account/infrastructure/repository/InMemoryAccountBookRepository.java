package com.example.fund.account.infrastructure.repository;

import com.example.fund.account.domain.model.AccountBook;
import com.example.fund.account.domain.repository.AccountBookRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("mock")
public class InMemoryAccountBookRepository implements AccountBookRepository {

    private final ConcurrentMap<Long, AccountBook> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public InMemoryAccountBookRepository() {
        // 初始化一个默认账本，用户ID固定为1
        AccountBook book = new AccountBook();
        book.setId(idGenerator.getAndIncrement());
        book.setUserId(1L);
        book.setName("默认账本");
        store.put(book.getId(), book);
    }

    @Override
    public List<AccountBook> findByUserId(Long userId) {
        List<AccountBook> result = new ArrayList<>();
        for (AccountBook book : store.values()) {
            if (book.getUserId().equals(userId)) {
                result.add(book);
            }
        }
        return result;
    }

    @Override
    public Optional<AccountBook> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public AccountBook save(AccountBook accountBook) {
        if (accountBook.getId() == null) {
            accountBook.setId(idGenerator.getAndIncrement());
        }
        store.put(accountBook.getId(), accountBook);
        return accountBook;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
