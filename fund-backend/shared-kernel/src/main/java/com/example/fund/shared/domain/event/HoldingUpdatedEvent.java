package com.example.fund.shared.domain.event;

import com.example.fund.shared.domain.DomainEvent;
import lombok.Getter;

/**
 * 持仓变更事件：新增、修改、删除、恢复等都会触发。
 */
@Getter
public class HoldingUpdatedEvent extends DomainEvent {

    public enum ChangeType {
        CREATED,
        UPDATED,
        DELETED,
        RESTORED
    }

    private final Long holdingId;
    private final Long accountBookId;
    private final ChangeType changeType;

    public HoldingUpdatedEvent(Long holdingId, Long accountBookId, ChangeType changeType) {
        this.holdingId = holdingId;
        this.accountBookId = accountBookId;
        this.changeType = changeType;
    }
}
