package com.example.fund.account.application;

import com.example.fund.account.domain.model.AccountBook;
import com.example.fund.account.domain.model.Feedback;
import com.example.fund.account.domain.model.UserPreference;
import com.example.fund.account.domain.model.UserProfile;
import com.example.fund.account.domain.repository.AccountBookRepository;
import com.example.fund.account.domain.repository.FeedbackRepository;
import com.example.fund.account.domain.repository.UserPreferenceRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountAppService {

    private static final Long DEMO_USER_ID = 1L;

    private final AccountBookRepository accountBookRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final FeedbackRepository feedbackRepository;

    public AccountAppService(AccountBookRepository accountBookRepository,
                             UserPreferenceRepository userPreferenceRepository,
                             FeedbackRepository feedbackRepository) {
        this.accountBookRepository = accountBookRepository;
        this.userPreferenceRepository = userPreferenceRepository;
        this.feedbackRepository = feedbackRepository;
    }

    public UserProfile getCurrentUserProfile() {
        UserProfile profile = new UserProfile();
        profile.setId(DEMO_USER_ID);
        profile.setUsername("demo_user");
        profile.setNickname("基金小助手");
        profile.setPhoneMasked("138****0000");
        return profile;
    }

    public List<AccountBook> listAccountBooks() {
        return accountBookRepository.findByUserId(DEMO_USER_ID);
    }

    public AccountBook createAccountBook(String name) {
        AccountBook book = new AccountBook();
        book.setUserId(DEMO_USER_ID);
        book.setName(name);
        return accountBookRepository.save(book);
    }

    public AccountBook updateAccountBook(Long id, String name) {
        AccountBook book = accountBookRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Account book not found"));
        book.setName(name);
        return accountBookRepository.save(book);
    }

    public void deleteAccountBook(Long id) {
        accountBookRepository.deleteById(id);
    }

    // ------- 偏好设置 -------

    @Cacheable(cacheNames = "user_preference", key = "'user:1'")
    public UserPreference getUserPreference() {
        return userPreferenceRepository.findByUserId(DEMO_USER_ID)
            .orElseGet(() -> {
                UserPreference p = new UserPreference();
                p.setUserId(DEMO_USER_ID);
                p.setLanguage("zh-CN");
                p.setTheme("light");
                p.setNotificationsEnabled(true);
                return userPreferenceRepository.save(p);
            });
    }

    @CacheEvict(cacheNames = "user_preference", key = "'user:1'")
    public UserPreference updateUserPreference(String language, String theme, boolean notificationsEnabled) {
        UserPreference p = getUserPreference();
        p.setLanguage(language);
        p.setTheme(theme);
        p.setNotificationsEnabled(notificationsEnabled);
        return userPreferenceRepository.save(p);
    }

    // ------- 意见反馈 -------

    public Feedback submitFeedback(String content, List<String> imageUrls) {
        Feedback feedback = new Feedback();
        feedback.setUserId(DEMO_USER_ID);
        feedback.setContent(content);
        feedback.setImageUrls(imageUrls);
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setStatus("received");
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> listFeedbacks() {
        return feedbackRepository.findByUserId(DEMO_USER_ID);
    }
}
