package com.jikgwan.chat;

import com.jikgwan.global.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "chat_members")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatMember extends BaseTimeEntity {

    public enum Role { HOST, MEMBER }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long roomId;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Role role;

    private Long lastReadMessageId;

    private OffsetDateTime leftAt;

    public ChatMember(Long roomId, Long userId, Role role) {
        this.roomId = roomId;
        this.userId = userId;
        this.role = role;
    }

    public boolean isActive() {
        return leftAt == null;
    }

    public void leave() {
        this.leftAt = OffsetDateTime.now();
    }

    public void rejoin() {
        this.leftAt = null;
    }
}
