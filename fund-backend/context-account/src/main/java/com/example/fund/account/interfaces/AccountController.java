package com.example.fund.account.interfaces;

import com.example.fund.account.application.AccountAppService;
import com.example.fund.account.domain.model.AccountBook;
import com.example.fund.account.domain.model.Feedback;
import com.example.fund.account.domain.model.UserPreference;
import com.example.fund.account.domain.model.UserProfile;
import com.example.fund.account.interfaces.dto.*;
import com.example.fund.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    private final AccountAppService accountAppService;

    public AccountController(AccountAppService accountAppService) {
        this.accountAppService = accountAppService;
    }

    @GetMapping("/profile")
    public ApiResponse<UserProfileResponse> getProfile() {
        UserProfile profile = accountAppService.getCurrentUserProfile();
        UserProfileResponse resp = new UserProfileResponse();
        resp.setId(profile.getId());
        resp.setUsername(profile.getUsername());
        resp.setNickname(profile.getNickname());
        resp.setPhoneMasked(profile.getPhoneMasked());
        return ApiResponse.success(resp);
    }

    @GetMapping("/books")
    public ApiResponse<List<AccountBookResponse>> listBooks() {
        List<AccountBook> books = accountAppService.listAccountBooks();
        List<AccountBookResponse> list = books.stream().map(book -> {
            AccountBookResponse resp = new AccountBookResponse();
            resp.setId(book.getId());
            resp.setName(book.getName());
            return resp;
        }).collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @PostMapping("/books")
    public ApiResponse<AccountBookResponse> createBook(@RequestBody @Valid AccountBookRequest request) {
        AccountBook book = accountAppService.createAccountBook(request.getName());
        AccountBookResponse resp = new AccountBookResponse();
        resp.setId(book.getId());
        resp.setName(book.getName());
        return ApiResponse.success(resp);
    }

    @PutMapping("/books/{id}")
    public ApiResponse<AccountBookResponse> updateBook(@PathVariable("id") Long id,
                                                       @RequestBody @Valid AccountBookRequest request) {
        AccountBook book = accountAppService.updateAccountBook(id, request.getName());
        AccountBookResponse resp = new AccountBookResponse();
        resp.setId(book.getId());
        resp.setName(book.getName());
        return ApiResponse.success(resp);
    }

    @DeleteMapping("/books/{id}")
    public ApiResponse<Boolean> deleteBook(@PathVariable("id") Long id) {
        accountAppService.deleteAccountBook(id);
        return ApiResponse.success(Boolean.TRUE);
    }

    // ------- 偏好设置 -------

    @GetMapping("/preferences")
    public ApiResponse<UserPreferenceResponse> getPreference() {
        UserPreference p = accountAppService.getUserPreference();
        UserPreferenceResponse resp = new UserPreferenceResponse();
        resp.setLanguage(p.getLanguage());
        resp.setTheme(p.getTheme());
        resp.setNotificationsEnabled(p.isNotificationsEnabled());
        return ApiResponse.success(resp);
    }

    @PutMapping("/preferences")
    public ApiResponse<UserPreferenceResponse> updatePreference(@RequestBody @Valid UserPreferenceRequest request) {
        UserPreference p = accountAppService.updateUserPreference(request.getLanguage(), request.getTheme(),
            request.isNotificationsEnabled());
        UserPreferenceResponse resp = new UserPreferenceResponse();
        resp.setLanguage(p.getLanguage());
        resp.setTheme(p.getTheme());
        resp.setNotificationsEnabled(p.isNotificationsEnabled());
        return ApiResponse.success(resp);
    }

    // ------- 意见反馈 -------

    @PostMapping("/feedback")
    public ApiResponse<FeedbackResponse> submitFeedback(@RequestBody @Valid FeedbackRequest request) {
        Feedback feedback = accountAppService.submitFeedback(request.getContent(), request.getImageUrls());
        FeedbackResponse resp = new FeedbackResponse();
        resp.setId(feedback.getId());
        resp.setContent(feedback.getContent());
        resp.setImageUrls(feedback.getImageUrls());
        resp.setCreatedAt(feedback.getCreatedAt());
        resp.setStatus(feedback.getStatus());
        return ApiResponse.success(resp);
    }

    @GetMapping("/feedback")
    public ApiResponse<List<FeedbackResponse>> listFeedback() {
        List<Feedback> list = accountAppService.listFeedbacks();
        List<FeedbackResponse> result = list.stream().map(f -> {
            FeedbackResponse resp = new FeedbackResponse();
            resp.setId(f.getId());
            resp.setContent(f.getContent());
            resp.setImageUrls(f.getImageUrls());
            resp.setCreatedAt(f.getCreatedAt());
            resp.setStatus(f.getStatus());
            return resp;
        }).collect(Collectors.toList());
        return ApiResponse.success(result);
    }

    // ------- 首页总览（静态模拟）-------

    @GetMapping("/home")
    public ApiResponse<HomeOverviewResponse> home() {
        HomeOverviewResponse resp = new HomeOverviewResponse();
        resp.setTotalAssets(150000.00);
        resp.setDailyProfit(1500.00);
        resp.setCumulativeProfit(25000.00);
        resp.setHoldingsCount(5);
        resp.setUnreadNotificationCount(1);
        resp.setRiskNotice("本工具仅提供数据参考，不构成投资建议，基金投资有风险，入市需谨慎");

        HomeOverviewResponse.HotFundItem f1 = new HomeOverviewResponse.HotFundItem();
        f1.setFundCode("001186");
        f1.setFundName("前海开源沪港深优势精选混合A");
        f1.setGrowthRate("3.21%");
        HomeOverviewResponse.HotFundItem f2 = new HomeOverviewResponse.HotFundItem();
        f2.setFundCode("005827");
        f2.setFundName("易方达蓝筹精选混合");
        f2.setGrowthRate("2.15%");
        resp.setHotFunds(List.of(f1, f2));
        return ApiResponse.success(resp);
    }
}
