package com.jikgwan.global.text;

import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 닉네임, 모집글, 신청 메시지, 채팅에 공통으로 쓰는 금칙어 필터.
 * BLOCK 단어는 저장 자체를 막고, MASK 단어는 ***로 가립니다.
 */
@Component
@RequiredArgsConstructor
public class BannedWordFilter {

    // 전화번호(010-1234-5678, 01012345678)와 계좌번호처럼 보이는 긴 숫자열
    private static final Pattern PHONE = Pattern.compile("01[016789][-\\s.]?\\d{3,4}[-\\s.]?\\d{4}");
    private static final Pattern ACCOUNT = Pattern.compile("\\d{2,6}-\\d{2,6}-\\d{2,8}|\\d{10,14}");

    private final BannedWordRepository repository;

    /** BLOCK 단어나 연락처가 있으면 BANNED_WORD를 던집니다. null과 빈 문자열은 통과합니다. */
    public void validate(String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        String normalized = normalize(text);
        boolean blocked = words().stream()
                .filter(w -> w.getAction() == BannedWord.Action.BLOCK)
                .anyMatch(w -> normalized.contains(normalize(w.getWord())));
        if (blocked || PHONE.matcher(text).find() || ACCOUNT.matcher(text).find()) {
            throw new BusinessException(ErrorCode.BANNED_WORD);
        }
    }

    public boolean isAllowed(String text) {
        try {
            validate(text);
            return true;
        } catch (BusinessException e) {
            return false;
        }
    }

    /** 검증 후 MASK 단어를 ***로 바꿔 돌려줍니다. */
    public String clean(String text) {
        validate(text);
        if (text == null) {
            return null;
        }
        String result = text;
        for (BannedWord w : words()) {
            if (w.getAction() == BannedWord.Action.MASK) {
                result = result.replace(w.getWord(), "***");
            }
        }
        return result;
    }

    private List<BannedWord> words() {
        // MVP는 목록이 작아 매번 읽습니다. 커지면 캐시로 바꿉니다.
        return repository.findAll();
    }

    private static String normalize(String s) {
        return s.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
    }
}
