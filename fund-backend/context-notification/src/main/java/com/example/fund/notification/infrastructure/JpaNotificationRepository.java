package com.example.fund.notification.infrastructure;

import com.example.fund.notification.domain.model.NotificationRecord;
import com.example.fund.notification.domain.model.NotificationSetting;
import com.example.fund.notification.domain.repository.NotificationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!mock")
@Transactional
public class JpaNotificationRepository implements NotificationRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<NotificationSetting> findSettingByUserId(Long userId) {
        List<NotificationSetting> list = entityManager.createQuery("select s from NotificationSetting s where s.userId = :userId", NotificationSetting.class)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public NotificationSetting saveSetting(NotificationSetting setting) {
        if (setting.getId() == null) {
            entityManager.persist(setting);
            return setting;
        } else {
            return entityManager.merge(setting);
        }
    }

    @Override
    public NotificationRecord saveRecord(NotificationRecord record) {
        if (record.getCreatedAt() == null) {
            record.setCreatedAt(LocalDateTime.now());
        }
        if (record.getId() == null) {
            entityManager.persist(record);
            return record;
        } else {
            return entityManager.merge(record);
        }
    }

    @Override
    public List<NotificationRecord> findRecordsByUserId(Long userId) {
        return entityManager.createQuery("select r from NotificationRecord r where r.userId = :userId order by r.createdAt desc", NotificationRecord.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
