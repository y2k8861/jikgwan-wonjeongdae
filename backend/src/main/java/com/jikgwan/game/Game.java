package com.jikgwan.game;

import com.jikgwan.global.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "games")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Game extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private short season;

    @Column(nullable = false)
    private OffsetDateTime startAt;

    @Column(nullable = false, length = 10)
    private String homeTeamCode;

    @Column(nullable = false, length = 10)
    private String awayTeamCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stadium_id")
    private Stadium stadium;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GameStatus status;

    public Game(OffsetDateTime startAt, String homeTeamCode, String awayTeamCode, Stadium stadium) {
        this.season = (short) startAt.getYear();
        this.startAt = startAt;
        this.homeTeamCode = homeTeamCode;
        this.awayTeamCode = awayTeamCode;
        this.stadium = stadium;
        this.status = GameStatus.SCHEDULED;
    }

    /** 모집과 신청은 경기 시작 전, 취소되지 않은 경기에만 받습니다. */
    public boolean isOpenForRecruiting(OffsetDateTime now) {
        return status == GameStatus.SCHEDULED && now.isBefore(startAt);
    }

    public boolean involves(String teamCode) {
        return homeTeamCode.equals(teamCode) || awayTeamCode.equals(teamCode);
    }

    public void cancel() {
        this.status = GameStatus.CANCELED;
    }
}
