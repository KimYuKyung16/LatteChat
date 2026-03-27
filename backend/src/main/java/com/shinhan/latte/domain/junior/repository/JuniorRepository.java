package com.shinhan.latte.domain.junior.repository;

import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.member.entity.Member;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JuniorRepository extends JpaRepository<Junior, Long> {

    Optional<Junior> findOptionalByMember(Member member);
}
