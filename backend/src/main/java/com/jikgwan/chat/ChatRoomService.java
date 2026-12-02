package com.jikgwan.chat;

import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 모집글 흐름에서 채팅방을 만들고 멤버를 넣고 빼는 일. 실시간 전송(STOMP)은 다음 단계에서 붙입니다. */
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class ChatRoomService {

    static final int OPEN_DAYS_AFTER_GAME = 7;

    private final ChatRoomRepository roomRepository;
    private final ChatMemberRepository memberRepository;
    private final ChatMessageRepository messageRepository;

    public ChatRoom openFor(Long postId, Long hostId, OffsetDateTime gameStartAt) {
        ChatRoom room = roomRepository.save(new ChatRoom(postId, gameStartAt.plusDays(OPEN_DAYS_AFTER_GAME)));
        memberRepository.save(new ChatMember(room.getId(), hostId, ChatMember.Role.HOST));
        return room;
    }

    public void join(Long postId, Long userId, String nickname) {
        ChatRoom room = room(postId);
        memberRepository.findByRoomIdAndUserId(room.getId(), userId)
                .ifPresentOrElse(ChatMember::rejoin,
                        () -> memberRepository.save(new ChatMember(room.getId(), userId, ChatMember.Role.MEMBER)));
        messageRepository.save(ChatMessage.system(room.getId(), nickname + "님이 들어왔어요"));
    }

    public void leave(Long postId, Long userId, String nickname) {
        ChatRoom room = room(postId);
        memberRepository.findByRoomIdAndUserId(room.getId(), userId).ifPresent(ChatMember::leave);
        messageRepository.save(ChatMessage.system(room.getId(), nickname + "님이 나갔어요"));
    }

    public void announce(Long postId, String content) {
        messageRepository.save(ChatMessage.system(room(postId).getId(), content));
    }

    private ChatRoom room(Long postId) {
        return roomRepository.findByPostId(postId).orElseThrow();
    }
}
