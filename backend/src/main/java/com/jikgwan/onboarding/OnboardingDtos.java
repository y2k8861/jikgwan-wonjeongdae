package com.jikgwan.onboarding;

import com.jikgwan.user.CheerStyle;
import com.jikgwan.user.Gender;
import com.jikgwan.user.PreferredPlace;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public final class OnboardingDtos {

    private OnboardingDtos() {
    }

    /** 실서비스는 identityVerificationId만, 테스트 모드는 name/birthDate/gender를 보냅니다. */
    public record IdentityRequest(String identityVerificationId, String name, LocalDate birthDate, Gender gender) {
    }

    public record ProfileRequest(@NotBlank @Size(min = 2, max = 10) String nickname,
                                 @Size(max = 500) String profileImageUrl) {
    }

    public record PreferencesRequest(String teamCode,
                                     @NotEmpty List<PreferredPlace> preferredPlaces,
                                     @NotEmpty List<CheerStyle> cheerStyles) {
    }

    public record TermsRequest(@NotEmpty List<@Valid Agreement> agreements) {

        public record Agreement(@NotNull TermsType type, @NotBlank String version, boolean agreed) {
        }
    }

    public record OnboardingStatus(boolean identityVerified, boolean profileDone, boolean preferencesDone,
                                   boolean completed) {
    }
}
