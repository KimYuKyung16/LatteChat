package com.shinhan.latte.domain.chat.service;

import com.shinhan.latte.domain.member.entity.MemberType;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatRoomSessionService {
    private final RedisTemplate<String, Object> redisTemplate;

    private String getRedisKey(Long chatRoomId) {
        return "chatRoom:" + chatRoomId + ":activeUsers";
    }

    public void enterChatRoom(Long chatRoomId, Long userId, MemberType memberType) {
        String key = getRedisKey(chatRoomId);
        String value = memberType + ":" + userId;
        redisTemplate.opsForSet().add(key, value);
    }

    public void leaveChatRoom(Long chatRoomId, Long userId, MemberType memberType) {
        String key = getRedisKey(chatRoomId);
        String value = memberType + ":" + userId;
        redisTemplate.opsForSet().remove(key, value);
    }

    public boolean checkUsersInChatRoom(Long chatRoomId, Long seniorId, Long juniorId) {
        String key = getRedisKey(chatRoomId);
        Set<Object> activeUsers = redisTemplate.opsForSet().members(key);
        if (activeUsers == null) return false;

        boolean seniorPresent = activeUsers.contains("SENIOR:" + seniorId);
        boolean juniorPresent = activeUsers.contains("JUNIOR:" + juniorId);

        return seniorPresent && juniorPresent;
    }

}
