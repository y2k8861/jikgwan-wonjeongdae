package com.jikgwan.onboarding;

import com.jikgwan.global.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "terms_agreements")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TermsAgreement extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TermsType termsType;

    @Column(nullable = false, length = 20)
    private String termsVersion;

    @Column(nullable = false)
    private boolean agreed;

    @Column(nullable = false)
    private OffsetDateTime agreedAt;

    public TermsAgreement(Long userId, TermsType termsType, String termsVersion, boolean agreed, OffsetDateTime agreedAt) {
        this.userId = userId;
        this.termsType = termsType;
        this.termsVersion = termsVersion;
        this.agreed = agreed;
        this.agreedAt = agreedAt;
    }
}
