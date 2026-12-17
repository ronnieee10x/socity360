package com.society360.repository;

import com.society360.domain.notice.NoticeRead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NoticeReadRepository extends JpaRepository<NoticeRead, UUID> {
    boolean existsByNoticeIdAndUserId(UUID noticeId, UUID userId);
    long countByNoticeId(UUID noticeId);
    void deleteAllByNoticeId(UUID noticeId);
}
