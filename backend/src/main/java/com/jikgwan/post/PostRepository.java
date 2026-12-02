package com.jikgwan.post;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
            select p from Post p join fetch p.author join fetch p.game g join fetch g.stadium
            where p.id = :id and p.deletedAt is null
            """)
    Optional<Post> findDetail(Long id);

    /** 수락처럼 인원을 바꾸는 작업은 행을 잠근 채 처리합니다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Post p where p.id = :id and p.deletedAt is null")
    Optional<Post> findForUpdate(Long id);

    boolean existsByAuthorIdAndGameIdAndStatusInAndDeletedAtIsNull(Long authorId, Long gameId,
                                                                   Collection<PostStatus> statuses);

    @Query("""
            select p from Post p join fetch p.author a join fetch p.game g
            where g.id = :gameId
              and p.deletedAt is null
              and p.status in (com.jikgwan.post.PostStatus.OPEN, com.jikgwan.post.PostStatus.FULL,
                               com.jikgwan.post.PostStatus.CLOSED)
              and (:cursor is null or p.id < :cursor)
              and (:type is null or p.type = :type)
              and (:teamCondition is null or p.teamCondition = :teamCondition)
              and (:genderCondition is null or p.genderCondition = :genderCondition)
              and (:hasTicket is null or p.hasTicket = :hasTicket)
              and a.id not in :hiddenAuthorIds
              and (:onlyApplicable = false or (
                    p.status = com.jikgwan.post.PostStatus.OPEN
                    and a.id <> :me
                    and (p.teamCondition = com.jikgwan.post.TeamCondition.ANY
                         or (p.teamCondition = com.jikgwan.post.TeamCondition.HOME_ONLY and g.homeTeamCode = :myTeam)
                         or (p.teamCondition = com.jikgwan.post.TeamCondition.AWAY_ONLY and g.awayTeamCode = :myTeam))
                    and (p.genderCondition = com.jikgwan.post.GenderCondition.ANY or a.gender = :myGender)))
            order by p.id desc
            """)
    List<Post> search(Long gameId, Long cursor, PostType type, TeamCondition teamCondition,
                      GenderCondition genderCondition, Boolean hasTicket, Collection<Long> hiddenAuthorIds,
                      boolean onlyApplicable, Long me, String myTeam, com.jikgwan.user.Gender myGender,
                      Pageable pageable);

    @Query("""
            select p from Post p join fetch p.game g
            where p.author.id = :authorId and (:status is null or p.status = :status)
              and (:cursor is null or p.id < :cursor)
            order by p.id desc
            """)
    List<Post> findMine(Long authorId, PostStatus status, Long cursor, Pageable pageable);

    @Query("""
            select p.game.id, count(p) from Post p
            where p.game.id in :gameIds and p.status = com.jikgwan.post.PostStatus.OPEN and p.deletedAt is null
            group by p.game.id
            """)
    List<Object[]> countOpenRows(Collection<Long> gameIds);

    default Map<Long, Long> countOpenByGameIds(Collection<Long> gameIds) {
        if (gameIds.isEmpty()) {
            return Map.of();
        }
        return countOpenRows(gameIds).stream()
                .collect(Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));
    }
}
