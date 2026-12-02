package com.jikgwan.game;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface GameRepository extends JpaRepository<Game, Long> {

    @Query("""
            select g from Game g join fetch g.stadium
            where g.startAt >= :from and g.startAt < :to
              and (:team is null or g.homeTeamCode = :team or g.awayTeamCode = :team)
            order by g.startAt, g.id
            """)
    List<Game> findByDay(OffsetDateTime from, OffsetDateTime to, String team);
}
