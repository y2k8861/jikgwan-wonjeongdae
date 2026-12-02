package com.jikgwan.user;

import com.jikgwan.global.common.ApiResponse;
import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import com.jikgwan.global.security.AuthUser;
import com.jikgwan.global.text.BannedWordFilter;
import com.jikgwan.user.UserDtos.MyProfile;
import com.jikgwan.user.UserDtos.NicknameAvailability;
import com.jikgwan.user.UserDtos.ProfileCard;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserController {

    private final UserRepository userRepository;
    private final BannedWordFilter bannedWordFilter;

    @GetMapping("/nickname-availability")
    public ApiResponse<NicknameAvailability> nicknameAvailability(@RequestParam String nickname) {
        String n = nickname.strip();
        if (n.length() < 2 || n.length() > 10) {
            return ApiResponse.of(new NicknameAvailability(false, "LENGTH"));
        }
        if (!bannedWordFilter.isAllowed(n)) {
            return ApiResponse.of(new NicknameAvailability(false, "BANNED_WORD"));
        }
        if (userRepository.existsByNickname(n)) {
            return ApiResponse.of(new NicknameAvailability(false, "NICKNAME_TAKEN"));
        }
        return ApiResponse.of(new NicknameAvailability(true, null));
    }

    @GetMapping("/me")
    public ApiResponse<MyProfile> me(@AuthenticationPrincipal AuthUser user) {
        return ApiResponse.of(MyProfile.from(find(user.id())));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProfileCard> profile(@PathVariable Long id) {
        return ApiResponse.of(ProfileCard.from(find(id)));
    }

    private User find(Long id) {
        return userRepository.findById(id)
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }
}
