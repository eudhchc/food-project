package com.yun.myproject.member;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(String email);

    // 수정할 때 쓴다. 내 이메일은 빼고 다른 회원만 확인한다.
    boolean existsByEmailAndIdNot(String email, Long id);
}
