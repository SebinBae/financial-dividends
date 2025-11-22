package com.sebin.repository;

import com.sebin.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<MemberEntity, Long> {
    //id를 기준으로 회원 정보를 불러옴
    Optional<MemberEntity> findByUsername(String username);

    // 회원가입을 할 떄 이미 존재하는 아이디 여부 확인
    boolean existsByUsername(String username);
}
