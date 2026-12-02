package com.jikgwan.application;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Optional<Application> findByPostIdAndApplicantId(Long postId, Long applicantId);

    boolean existsByPostIdAndApplicantId(Long postId, Long applicantId);

    @Query("""
            select a from Application a join fetch a.applicant
            where a.post.id = :postId order by a.id
            """)
    List<Application> findByPostWithApplicant(Long postId);

    @Query("""
            select a from Application a join fetch a.post p join fetch p.game
            where a.applicant.id = :applicantId and (:status is null or a.status = :status)
              and (:cursor is null or a.id < :cursor)
            order by a.id desc
            """)
    List<Application> findMine(Long applicantId, ApplicationStatus status, Long cursor, Pageable pageable);

    @Query("""
            select a.applicant.id from Application a
            where a.post.id = :postId and a.status = com.jikgwan.application.ApplicationStatus.PENDING
            """)
    List<Long> findPendingApplicantIds(Long postId);

    /** 모집이 FULL/CLOSED/CANCELED가 되면 남은 대기 신청을 한 번에 정리합니다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Application a set a.status = com.jikgwan.application.ApplicationStatus.AUTO_REJECTED,
                   a.decidedAt = CURRENT_TIMESTAMP
            where a.post.id = :postId and a.status = com.jikgwan.application.ApplicationStatus.PENDING
            """)
    int autoRejectPending(Long postId);
}
