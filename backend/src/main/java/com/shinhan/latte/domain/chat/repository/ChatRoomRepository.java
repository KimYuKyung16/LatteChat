package com.shinhan.latte.domain.chat.repository;

import com.shinhan.latte.domain.chat.entity.ChatRoom;
import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.member.entity.MemberType;
import com.shinhan.latte.domain.senior.entity.Senior;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    Optional<ChatRoom> findBySeniorAndJunior(Senior senior, Junior junior);

    List<ChatRoom> findByJuniorOrderByLastMessageAtDesc(Junior junior);

    List<ChatRoom> findBySeniorOrderByLastMessageAtDesc(Senior senior);
}
