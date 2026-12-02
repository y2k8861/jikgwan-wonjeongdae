package com.jikgwan.post;

import com.jikgwan.game.Game;
import com.jikgwan.global.entity.BaseTimeEntity;
import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import com.jikgwan.user.User;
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
import jakarta.persistence.Version;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "posts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private User author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id")
    private Game game;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostType type;

    @Column(nullable = false, length = 40)
    private String title;

    private Boolean hasTicket;

    @Column(length = 50)
    private String seatArea;

    @Column(length = 100)
    private String meetPlace;

    private OffsetDateTime meetAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TeamCondition teamCondition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GenderCondition genderCondition;

    @Column(nullable = false)
    private short capacity;

    @Column(nullable = false)
    private short memberCount;

    @Column(length = 300)
    private String conditionsText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostStatus status;

    @Version
    private int version;

    private OffsetDateTime deletedAt;

    @Builder
    private Post(User author, Game game, PostType type, String title, Boolean hasTicket, String seatArea,
                 String meetPlace, OffsetDateTime meetAt, TeamCondition teamCondition,
                 GenderCondition genderCondition, int capacity, String conditionsText) {
        this.author = author;
        this.game = game;
        this.type = type;
        this.title = title;
        this.hasTicket = hasTicket;
        this.seatArea = seatArea;
        this.meetPlace = meetPlace;
        this.meetAt = meetAt;
        this.teamCondition = teamCondition;
        this.genderCondition = genderCondition;
        this.capacity = (short) capacity;
        this.memberCount = 1;
        this.conditionsText = conditionsText;
        this.status = PostStatus.OPEN;
    }

    public boolean isAuthor(Long userId) {
        return author.getId().equals(userId);
    }

    public int seatsLeft() {
        return capacity - memberCount;
    }

    /** 수락 한 건. 정원이 차면 FULL이 되고 true를 돌려줍니다. */
    public boolean addMember() {
        if (status == PostStatus.FULL || memberCount >= capacity) {
            throw new BusinessException(ErrorCode.POST_FULL);
        }
        if (status != PostStatus.OPEN) {
            throw new BusinessException(ErrorCode.POST_CLOSED);
        }
        memberCount++;
        if (memberCount == capacity) {
            status = PostStatus.FULL;
            return true;
        }
        return false;
    }

    /** 수락된 사람이 나가면 인원을 줄이고, FULL이었다면 다시 OPEN으로 엽니다. */
    public void removeMember() {
        if (memberCount > 1) {
            memberCount--;
        }
        if (status == PostStatus.FULL) {
            status = PostStatus.OPEN;
        }
    }

    public void close() {
        if (status != PostStatus.OPEN && status != PostStatus.FULL) {
            throw new BusinessException(ErrorCode.INVALID_STATE);
        }
        status = PostStatus.CLOSED;
    }

    public void cancel() {
        if (status == PostStatus.CANCELED || status == PostStatus.DONE) {
            throw new BusinessException(ErrorCode.INVALID_STATE);
        }
        status = PostStatus.CANCELED;
        deletedAt = OffsetDateTime.now();
    }

    public void edit(String title, String meetPlace, OffsetDateTime meetAt, String conditionsText, Integer capacity) {
        if (title != null) {
            this.title = title;
        }
        if (meetPlace != null && type != PostType.HOME_CHAT) {
            this.meetPlace = meetPlace;
        }
        if (meetAt != null && type != PostType.HOME_CHAT) {
            this.meetAt = meetAt;
        }
        if (conditionsText != null) {
            this.conditionsText = conditionsText;
        }
        if (capacity != null) {
            if (capacity < memberCount || capacity < 2 || capacity > 10) {
                throw new BusinessException(ErrorCode.INVALID_INPUT, "정원은 지금 인원보다 작게 줄일 수 없어요");
            }
            this.capacity = capacity.shortValue();
            if (status == PostStatus.FULL && memberCount < capacity) {
                status = PostStatus.OPEN;
            } else if (status == PostStatus.OPEN && memberCount == capacity) {
                status = PostStatus.FULL;
            }
        }
    }
}
