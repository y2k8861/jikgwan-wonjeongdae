package com.jikgwan.game;

import java.time.OffsetDateTime;

public final class GameDtos {

    private GameDtos() {
    }

    public record TeamResponse(String code, String name) {

        public static TeamResponse from(Team t) {
            return new TeamResponse(t.getCode(), t.getName());
        }
    }

    public record GameResponse(Long id, OffsetDateTime startAt, String homeTeamCode, String awayTeamCode,
                               String stadiumName, GameStatus status, long openPostCount) {

        public static GameResponse from(Game g, long openPostCount) {
            return new GameResponse(g.getId(), g.getStartAt(), g.getHomeTeamCode(), g.getAwayTeamCode(),
                    g.getStadium().getName(), g.getStatus(), openPostCount);
        }
    }
}
