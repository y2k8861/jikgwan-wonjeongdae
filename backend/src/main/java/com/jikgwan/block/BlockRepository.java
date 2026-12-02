package com.jikgwan.block;

import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BlockRepository extends JpaRepository<Block, Block.Id> {

    /** 한쪽만 차단해도 서로 안 보이므로 양방향으로 확인합니다. */
    @Query("""
            select count(b) > 0 from Block b
            where (b.id.blockerId = :a and b.id.blockedId = :b)
               or (b.id.blockerId = :b and b.id.blockedId = :a)
            """)
    boolean existsBetween(Long a, Long b);

    @Query("""
            select case when b.id.blockerId = :userId then b.id.blockedId else b.id.blockerId end
            from Block b where b.id.blockerId = :userId or b.id.blockedId = :userId
            """)
    Set<Long> findRelatedUserIds(Long userId);
}
