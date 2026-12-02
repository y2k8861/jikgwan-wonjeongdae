package com.jikgwan.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("select u.status from User u where u.id = :id")
    Optional<UserStatus> findStatusById(Long id);

    boolean existsByNickname(String nickname);

    boolean existsByNicknameAndIdNot(String nickname, Long id);

    /** 탈퇴하지 않은 회원 중 같은 CI */
    boolean existsByCiHashAndDeletedAtIsNull(String ciHash);

    /** 가장 최근에 탈퇴한 같은 CI 회원 */
    Optional<User> findFirstByCiHashAndDeletedAtIsNotNullOrderByDeletedAtDesc(String ciHash);
}
