package com.example.fund.notification.application;

import com.example.fund.notification.domain.model.NotificationRecord;
import com.example.fund.notification.domain.model.NotificationSetting;
import com.example.fund.notification.domain.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationAppService {

    private static final Long DEMO_USER_ID = 1L;

    private final NotificationRepository repository;

    public NotificationAppService(NotificationRepository repository) {
        this.repository = repository;
    }

    public NotificationSetting getSetting() {
        return repository.findSettingByUserId(DEMO_USER_ID)
            .orElseGet(() -> {
                NotificationSetting s = new NotificationSetting();
                s.setUserId(DEMO_USER_ID);
                s.setNetValueEnabled(true);
                s.setThresholdEnabled(true);
                s.setReportEnabled(true);
                return repository.saveSetting(s);
            });
    }

    public NotificationSetting updateSetting(boolean netValueEnabled, boolean thresholdEnabled, boolean reportEnabled) {
        NotificationSetting s = getSetting();
        s.setNetValueEnabled(netValueEnabled);
        s.setThresholdEnabled(thresholdEnabled);
        s.setReportEnabled(reportEnabled);
        return repository.saveSetting(s);
    }

    public List<NotificationRecord> listRecords() {
        // 初始化一条示例记录
        List<NotificationRecord> existing = repository.findRecordsByUserId(DEMO_USER_ID);
        if (existing.isEmpty()) {
            NotificationRecord r = new NotificationRecord();
            r.setUserId(DEMO_USER_ID);
            r.setType("report");
            r.setTitle("每周盈亏周报");
            r.setContent("上周总盈亏 +1500.00 元，点击查看详情");
            r.setCreatedAt(LocalDateTime.now().minusHours(2));
            repository.saveRecord(r);
            existing = repository.findRecordsByUserId(DEMO_USER_ID);
        }
        return existing;
    }

    public void createReportNotification(Long accountBookId, String reportType) {
        NotificationSetting setting = getSetting();
        if (!setting.isReportEnabled()) {
            return;
        }
        NotificationRecord r = new NotificationRecord();
        r.setUserId(DEMO_USER_ID);
        r.setType("report");
        r.setTitle("新的" + reportType + "盈亏报告");
        r.setContent("账本 " + accountBookId + " 已生成 " + reportType + " 报告，点击查看详情");
        repository.saveRecord(r);
    }

    public void createHoldingUpdatedNotification(Long accountBookId) {
        NotificationSetting setting = getSetting();
        if (!setting.isNetValueEnabled()) {
            return;
        }
        NotificationRecord r = new NotificationRecord();
        r.setUserId(DEMO_USER_ID);
        r.setType("netValue");
        r.setTitle("持仓已更新");
        r.setContent("账本 " + accountBookId + " 的持仓数据已同步刷新。");
        repository.saveRecord(r);
    }
}
