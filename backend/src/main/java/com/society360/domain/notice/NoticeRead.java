package com.society360.domain.notice;

import com.society360.domain.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notice_reads", uniqueConstraints = {
        @UniqueConstraint(name = "uq_notice_user_read", columnNames = {"notice_id", "user_id"})
})
public class NoticeRead extends BaseEntity {

    @Column(name = "notice_id", nullable = false)
    private UUID noticeId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "read_at", nullable = false)
    private Instant readAt = Instant.now();

    public NoticeRead() {}

    public NoticeRead(UUID noticeId, UUID userId) {
        this.noticeId = noticeId;
        this.userId = userId;
        this.readAt = Instant.now();
    }

    public UUID getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(UUID noticeId) {
        this.noticeId = noticeId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }
}
