package com.jikgwan.block;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "blocks")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Block {

    @EmbeddedId
    private Id id;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public Block(Long blockerId, Long blockedId) {
        this.id = new Id(blockerId, blockedId);
        this.createdAt = OffsetDateTime.now();
    }

    @Getter
    @Embeddable
    @EqualsAndHashCode
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    public static class Id implements Serializable {

        private Long blockerId;
        private Long blockedId;

        public Id(Long blockerId, Long blockedId) {
            this.blockerId = blockerId;
            this.blockedId = blockedId;
        }
    }
}
