package com.jikgwan.onboarding;

import com.jikgwan.game.TeamRepository;
import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import com.jikgwan.global.text.BannedWordFilter;
import com.jikgwan.onboarding.OnboardingDtos.IdentityRequest;
import com.jikgwan.onboarding.OnboardingDtos.OnboardingStatus;
import com.jikgwan.onboarding.OnboardingDtos.PreferencesRequest;
import com.jikgwan.onboarding.OnboardingDtos.ProfileRequest;
import com.jikgwan.onboarding.OnboardingDtos.TermsRequest;
import com.jikgwan.user.User;
import com.jikgwan.user.UserRepository;
import com.jikgwan.user.UserStatus;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    static final int REJOIN_RESTRICT_DAYS = 30;

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final TermsAgreementRepository termsAgreementRepository;
    private final IdentityVerifier identityVerifier;
    private final BannedWordFilter bannedWordFilter;

    /** 1단계: 본인 확인. 만 19세 미만, 중복 가입, 탈퇴 후 30일 이내를 막습니다. */
    @Transactional
    public OnboardingStatus verifyIdentity(Long userId, IdentityRequest request) {
        User user = pendingUser(userId);
        IdentityVerifier.Result result = identityVerifier.verify(request);
        if (!User.isAdult(result.birthDate(), LocalDate.now())) {
            throw new BusinessException(ErrorCode.UNDER_AGE);
        }
        String ciHash = sha256(result.ci());
        if (userRepository.existsByCiHashAndDeletedAtIsNull(ciHash) && !ciHash.equals(user.getCiHash())) {
            throw new BusinessException(ErrorCode.DUPLICATE_CI);
        }
        userRepository.findFirstByCiHashAndDeletedAtIsNotNullOrderByDeletedAtDesc(ciHash)
                .filter(w -> w.getDeletedAt().isAfter(OffsetDateTime.now().minusDays(REJOIN_RESTRICT_DAYS)))
                .ifPresent(w -> {
                    throw new BusinessException(ErrorCode.REJOIN_RESTRICTED);
                });
        user.verifyIdentity(ciHash, result.gender(), result.birthDate());
        return status(user);
    }

    /** 2단계: 닉네임과 사진 */
    @Transactional
    public OnboardingStatus updateProfile(Long userId, ProfileRequest request) {
        User user = pendingUser(userId);
        requireIdentity(user);
        String nickname = request.nickname().strip();
        bannedWordFilter.validate(nickname);
        if (userRepository.existsByNicknameAndIdNot(nickname, userId)) {
            throw new BusinessException(ErrorCode.NICKNAME_TAKEN);
        }
        user.updateProfile(nickname, request.profileImageUrl());
        return status(user);
    }

    /** 3단계: 응원 구단(없으면 null), 선호 장소, 응원 스타일 */
    @Transactional
    public OnboardingStatus updatePreferences(Long userId, PreferencesRequest request) {
        User user = pendingUser(userId);
        requireIdentity(user);
        if (request.teamCode() != null && !teamRepository.existsById(request.teamCode())) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "없는 구단이에요");
        }
        user.updatePreferences(request.teamCode(),
                request.preferredPlaces().stream().distinct().map(Enum::name).toList(),
                request.cheerStyles().stream().distinct().map(Enum::name).toList());
        return status(user);
    }

    /** 4단계: 약관. 앞 단계를 모두 마치고 필수 약관에 동의하면 ACTIVE가 됩니다. */
    @Transactional
    public OnboardingStatus agreeTerms(Long userId, TermsRequest request) {
        User user = pendingUser(userId);
        requireIdentity(user);
        if (!user.hasProfile() || !user.hasPreferences()) {
            throw new BusinessException(ErrorCode.INVALID_STATE, "프로필과 야구 성향을 먼저 입력해 주세요");
        }
        Set<TermsType> agreed = request.agreements().stream()
                .filter(TermsRequest.Agreement::agreed)
                .map(TermsRequest.Agreement::type)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(TermsType.class)));
        boolean allRequired = EnumSet.allOf(TermsType.class).stream()
                .filter(TermsType::isRequired)
                .allMatch(agreed::contains);
        if (!allRequired) {
            throw new BusinessException(ErrorCode.REQUIRED_TERMS);
        }
        OffsetDateTime now = OffsetDateTime.now();
        request.agreements().forEach(a -> termsAgreementRepository.save(
                new TermsAgreement(userId, a.type(), a.version(), a.agreed(), now)));
        user.activate();
        return status(user);
    }

    @Transactional(readOnly = true)
    public OnboardingStatus getStatus(Long userId) {
        return status(userRepository.findById(userId).orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN)));
    }

    private User pendingUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));
        if (user.getStatus() != UserStatus.PENDING_ONBOARDING) {
            throw new BusinessException(ErrorCode.INVALID_STATE, "이미 가입을 마쳤어요");
        }
        return user;
    }

    private static void requireIdentity(User user) {
        if (!user.isIdentityVerified()) {
            throw new BusinessException(ErrorCode.IDENTITY_REQUIRED);
        }
    }

    private static OnboardingStatus status(User user) {
        return new OnboardingStatus(user.isIdentityVerified(), user.hasProfile(), user.hasPreferences(),
                user.getStatus() == UserStatus.ACTIVE);
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
