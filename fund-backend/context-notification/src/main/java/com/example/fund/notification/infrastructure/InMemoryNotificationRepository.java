package com.example.fund.notification.infrastructure;

import com.example.fund.notification.domain.model.NotificationRecord;
import com.example.fund.notification.domain.model.NotificationSetting;
import com.example.fund.notification.domain.repository.NotificationRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("mock")
public class InMemoryNotificationRepository implements NotificationRepository {

    private final ConcurrentMap<Long, NotificationSetting> settingStore = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, NotificationRecord> recordStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Optional<NotificationSetting> findSettingByUserId(Long userId) {
        return Optional.ofNullable(settingStore.get(userId));
    }

    @Override
    public NotificationSetting saveSetting(NotificationSetting setting) {
        settingStore.put(setting.getUserId(), setting);
        return setting;
    }

    @Override
    public NotificationRecord saveRecord(NotificationRecord record) {
        if (record.getId() == null) {
            record.setId(idGenerator.getAndIncrement());
        }
        if (record.getCreatedAt() == null) {
            record.setCreatedAt(LocalDateTime.now());
        }
        recordStore.put(record.getId(), record);
        return record;
    }

    @Override
    public List<NotificationRecord> findRecordsByUserId(Long userId) {
        List<NotificationRecord> list = new ArrayList<>();
        for (NotificationRecord r : recordStore.values()) {
            if (r.getUserId().equals(userId)) {
                list.add(r);
            }
        }
        return list;
    }
}
