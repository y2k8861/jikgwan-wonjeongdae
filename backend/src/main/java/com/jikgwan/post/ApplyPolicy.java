package com.jikgwan.post;

import com.jikgwan.block.BlockRepository;
import com.jikgwan.global.error.ErrorCode;
import com.jikgwan.user.User;
import java.time.OffsetDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 신청 가능 여부를 한 곳에서 판단합니다. 상세 화면의 canApply/cannotApplyReason과
 * 실제 신청 API가 같은 규칙을 씁니다. 이미 신청했는지는 호출하는 쪽에서 확인합니다.
 */
@Component
@RequiredArgsConstructor
public class ApplyPolicy {

    private final BlockRepository blockRepository;

    public Optional<ErrorCode> check(Post post, User applicant) {
        if (post.isAuthor(applicant.getId())) {
            return Optional.of(ErrorCode.OWN_POST);
        }
        if (blockRepository.existsBetween(post.getAuthor().getId(), applicant.getId())) {
            return Optional.of(ErrorCode.BLOCKED_USER);
        }
        if (post.getStatus() == PostStatus.FULL) {
            return Optional.of(ErrorCode.POST_FULL);
        }
        if (post.getStatus() != PostStatus.OPEN || !post.getGame().isOpenForRecruiting(OffsetDateTime.now())) {
            return Optional.of(ErrorCode.POST_CLOSED);
        }
        if (applicant.isRestricted()) {
            return Optional.of(ErrorCode.APPLY_RESTRICTED);
        }
        if (!matchesTeam(post, applicant) || !matchesGender(post, applicant)) {
            return Optional.of(ErrorCode.CONDITION_MISMATCH);
        }
        return Optional.empty();
    }

    private static boolean matchesTeam(Post post, User applicant) {
        String team = applicant.getTeamCode();
        return switch (post.getTeamCondition()) {
            case ANY -> true;
            case HOME_ONLY -> post.getGame().getHomeTeamCode().equals(team);
            case AWAY_ONLY -> post.getGame().getAwayTeamCode().equals(team);
        };
    }

    private static boolean matchesGender(Post post, User applicant) {
        return post.getGenderCondition() == GenderCondition.ANY
                || post.getAuthor().getGender() == applicant.getGender();
    }
}
