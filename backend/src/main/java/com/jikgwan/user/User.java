package com.jikgwan.user;

import com.jikgwan.global.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseTimeEntity {

    public static final int RESTRICT_NO_SHOW_COUNT = 2;
    public static final int ADULT_AGE = 19;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "char(64)")
    private String ciHash;

    @Column(length = 10)
    private String nickname;

    @Column(length = 500)
    private String profileImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(length = 1)
    private Gender gender;

    private LocalDate birthDate;

    /** null이면 특정 구단 없음(ALL) */
    @Column(length = 10)
    private String teamCode;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]", nullable = false)
    private List<String> preferredPlaces = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]", nullable = false)
    private List<String> cheerStyles = new ArrayList<>();

    @Column(nullable = false, precision = 4, scale = 1)
    private BigDecimal mannerTemp = new BigDecimal("36.5");

    @Column(nullable = false)
    private short noShowCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Role role = Role.USER;

    private OffsetDateTime deletedAt;

    public static User newPending() {
        User user = new User();
        user.status = UserStatus.PENDING_ONBOARDING;
        return user;
    }

    public void verifyIdentity(String ciHash, Gender gender, LocalDate birthDate) {
        this.ciHash = ciHash;
        this.gender = gender;
        this.birthDate = birthDate;
    }

    public boolean isIdentityVerified() {
        return ciHash != null;
    }

    public void updateProfile(String nickname, String profileImageUrl) {
        this.nickname = nickname;
        this.profileImageUrl = profileImageUrl;
    }

    public void updatePreferences(String teamCode, List<String> preferredPlaces, List<String> cheerStyles) {
        this.teamCode = teamCode;
        this.preferredPlaces = new ArrayList<>(preferredPlaces);
        this.cheerStyles = new ArrayList<>(cheerStyles);
    }

    public boolean hasProfile() {
        return nickname != null;
    }

    public boolean hasPreferences() {
        return !preferredPlaces.isEmpty() && !cheerStyles.isEmpty();
    }

    public void activate() {
        this.status = UserStatus.ACTIVE;
    }

    public boolean isRestricted() {
        return noShowCount >= RESTRICT_NO_SHOW_COUNT;
    }

    public static boolean isAdult(LocalDate birthDate, LocalDate today) {
        return Period.between(birthDate, today).getYears() >= ADULT_AGE;
    }
}
