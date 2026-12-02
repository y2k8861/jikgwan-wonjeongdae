package com.jikgwan.application;

import com.jikgwan.global.entity.BaseTimeEntity;
import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import com.jikgwan.post.Post;
import com.jikgwan.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "applications")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Application extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "applicant_id")
    private User applicant;

    @Column(length = 100)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    private OffsetDateTime decidedAt;

    public Application(Post post, User applicant, String message) {
        this.post = post;
        this.applicant = applicant;
        this.message = message;
        this.status = ApplicationStatus.PENDING;
    }

    public void accept() {
        requirePending();
        status = ApplicationStatus.ACCEPTED;
        decidedAt = OffsetDateTime.now();
    }

    public void reject() {
        requirePending();
        status = ApplicationStatus.REJECTED;
        decidedAt = OffsetDateTime.now();
    }

    /** 취소 전 상태를 돌려줍니다. 수락 후 취소면 인원과 채팅방을 정리해야 합니다. */
    public ApplicationStatus cancel() {
        ApplicationStatus before = status;
        if (before != ApplicationStatus.PENDING && before != ApplicationStatus.ACCEPTED) {
            throw new BusinessException(ErrorCode.INVALID_STATE);
        }
        status = ApplicationStatus.CANCELED;
        return before;
    }

    private void requirePending() {
        if (status != ApplicationStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_STATE, "대기 중인 신청만 처리할 수 있어요");
        }
    }
}
