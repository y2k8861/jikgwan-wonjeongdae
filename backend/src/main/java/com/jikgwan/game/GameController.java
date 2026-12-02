package com.jikgwan.game;

import com.jikgwan.game.GameDtos.GameResponse;
import com.jikgwan.game.GameDtos.TeamResponse;
import com.jikgwan.global.common.ApiResponse;
import com.jikgwan.global.common.Clock;
import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import com.jikgwan.post.PostRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameController {

    private final TeamRepository teamRepository;
    private final GameRepository gameRepository;
    private final PostRepository postRepository;

    @GetMapping("/teams")
    public ApiResponse<List<TeamResponse>> teams() {
        return ApiResponse.of(teamRepository.findAll().stream().map(TeamResponse::from).toList());
    }

    /** 날짜별 경기. 각 경기에 열린 모집글 수(openPostCount)를 붙입니다. */
    @GetMapping("/games")
    public ApiResponse<List<GameResponse>> games(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String team) {
        OffsetDateTime from = date.atStartOfDay(Clock.KST).toOffsetDateTime();
        List<Game> games = gameRepository.findByDay(from, from.plusDays(1), team);
        Map<Long, Long> counts = postRepository.countOpenByGameIds(games.stream().map(Game::getId).toList());
        return ApiResponse.of(games.stream()
                .map(g -> GameResponse.from(g, counts.getOrDefault(g.getId(), 0L)))
                .toList());
    }

    @GetMapping("/games/{id}")
    public ApiResponse<GameResponse> game(@PathVariable Long id) {
        Game game = gameRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        long count = postRepository.countOpenByGameIds(List.of(id)).getOrDefault(id, 0L);
        return ApiResponse.of(GameResponse.from(game, count));
    }
}
