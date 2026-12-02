package com.jikgwan.user;

import java.math.BigDecimal;
import java.util.List;

public final class UserDtos {

    private UserDtos() {
    }

    public record NicknameAvailability(boolean available, String reason) {
    }

    public record MyProfile(Long id, String nickname, String profileImageUrl, String teamCode,
                            List<String> preferredPlaces, List<String> cheerStyles,
                            BigDecimal mannerTemp, int noShowCount) {

        public static MyProfile from(User u) {
            return new MyProfile(u.getId(), u.getNickname(), u.getProfileImageUrl(), u.getTeamCode(),
                    u.getPreferredPlaces(), u.getCheerStyles(), u.getMannerTemp(), u.getNoShowCount());
        }
    }

    /** 신청자 카드와 공개 프로필에 쓰는 요약 */
    public record ProfileCard(Long id, String nickname, String profileImageUrl, String teamCode,
                              List<String> cheerStyles, BigDecimal mannerTemp) {

        public static ProfileCard from(User u) {
            return new ProfileCard(u.getId(), u.getNickname(), u.getProfileImageUrl(), u.getTeamCode(),
                    u.getCheerStyles(), u.getMannerTemp());
        }
    }
}
