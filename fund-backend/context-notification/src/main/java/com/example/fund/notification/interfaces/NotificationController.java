package com.example.fund.notification.interfaces;

import com.example.fund.notification.application.NotificationAppService;
import com.example.fund.notification.domain.model.NotificationRecord;
import com.example.fund.notification.domain.model.NotificationSetting;
import com.example.fund.notification.interfaces.dto.NotificationRecordResponse;
import com.example.fund.notification.interfaces.dto.NotificationSettingResponse;
import com.example.fund.notification.interfaces.dto.NotificationSettingUpdateRequest;
import com.example.fund.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/notification")
public class NotificationController {

    private final NotificationAppService appService;

    public NotificationController(NotificationAppService appService) {
        this.appService = appService;
    }

    @GetMapping("/settings")
    public ApiResponse<NotificationSettingResponse> getSetting() {
        NotificationSetting s = appService.getSetting();
        NotificationSettingResponse resp = new NotificationSettingResponse();
        resp.setNetValueEnabled(s.isNetValueEnabled());
        resp.setThresholdEnabled(s.isThresholdEnabled());
        resp.setReportEnabled(s.isReportEnabled());
        return ApiResponse.success(resp);
    }

    @PutMapping("/settings")
    public ApiResponse<NotificationSettingResponse> updateSetting(@RequestBody @Valid NotificationSettingUpdateRequest request) {
        NotificationSetting s = appService.updateSetting(request.isNetValueEnabled(),
            request.isThresholdEnabled(), request.isReportEnabled());
        NotificationSettingResponse resp = new NotificationSettingResponse();
        resp.setNetValueEnabled(s.isNetValueEnabled());
        resp.setThresholdEnabled(s.isThresholdEnabled());
        resp.setReportEnabled(s.isReportEnabled());
        return ApiResponse.success(resp);
    }

    @GetMapping("/records")
    public ApiResponse<List<NotificationRecordResponse>> records() {
        List<NotificationRecord> list = appService.listRecords();
        List<NotificationRecordResponse> result = list.stream().map(r -> {
            NotificationRecordResponse resp = new NotificationRecordResponse();
            resp.setId(r.getId());
            resp.setType(r.getType());
            resp.setTitle(r.getTitle());
            resp.setContent(r.getContent());
            resp.setCreatedAt(r.getCreatedAt());
            return resp;
        }).collect(Collectors.toList());
        return ApiResponse.success(result);
    }
}
