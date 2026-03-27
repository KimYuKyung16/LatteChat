package com.shinhan.latte.domain.seniorLetter.repository;

import com.shinhan.latte.domain.junior.entity.Junior;
import com.shinhan.latte.domain.senior.entity.Senior;
import com.shinhan.latte.domain.seniorLetter.entity.SeniorLetter;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeniorLetterRepository extends JpaRepository<SeniorLetter, Long> {

    Optional<SeniorLetter> findBySeniorAndLetterJunior(Senior senior, Junior junior);
}
