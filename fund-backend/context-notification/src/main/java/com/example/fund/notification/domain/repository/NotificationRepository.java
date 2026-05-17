package com.example.fund.notification.domain.repository;

import com.example.fund.notification.domain.model.NotificationRecord;
import com.example.fund.notification.domain.model.NotificationSetting;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository {

    Optional<NotificationSetting> findSettingByUserId(Long userId);

    NotificationSetting saveSetting(NotificationSetting setting);

    NotificationRecord saveRecord(NotificationRecord record);

    List<NotificationRecord> findRecordsByUserId(Long userId);
}
