package com.shinhan.latte.domain.senior.repository;

import com.shinhan.latte.domain.member.entity.Member;
import com.shinhan.latte.domain.senior.entity.Senior;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SeniorRepository extends JpaRepository<Senior, Long> {

    Optional<Senior> findOptionalByMember(Member member);
    List<Senior> findTop3ByOrderByAdoptDesc();

    // 재배정 X
//    @Query("""
//        SELECT s FROM Senior s
//        WHERE s.seniorId NOT IN (
//            SELECT la.senior.seniorId FROM LetterHistory la WHERE la.letter.letterId = :letterId
//        )
//        ORDER BY SIZE(s.letters) ASC
//    """)
//    List<Senior> findAssignableSeniors(@Param("letterId") Long letterId);

}
