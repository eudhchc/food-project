package com.yun.myproject.member;

import com.yun.myproject.common.ConflictException;
import com.yun.myproject.common.NotFoundException;
import com.yun.myproject.meal.MealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final MealRepository mealRepository;

    @Transactional
    public MemberResponse create(MemberRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new ConflictException("이미 등록된 이메일입니다.");
        }
        return MemberResponse.from(memberRepository.save(request.toEntity()));
    }

    public List<MemberResponse> getAll() {
        return memberRepository.findAll().stream()
                .map(MemberResponse::from)
                .toList();
    }

    public MemberResponse get(Long id) {
        return MemberResponse.from(find(id));
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = find(id);
        if (memberRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new ConflictException("이미 등록된 이메일입니다.");
        }
        member.update(request.email(), request.nickname(), request.gender(), request.birthDate(),
                request.height(), request.weight(), request.activityLevel(), request.goalType());
        return MemberResponse.from(member);
    }

    // 회원 없는 식사는 있을 수 없으므로 식사 기록을 먼저 지운다.
    // 한 트랜잭션이라서 중간에 실패하면 둘 다 지워지지 않는다.
    @Transactional
    public void delete(Long id) {
        Member member = find(id);
        mealRepository.deleteByMemberId(id);
        memberRepository.delete(member);
    }

    // 다른 Service가 회원 엔티티가 필요할 때 쓴다
    public Member find(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("회원을 찾을 수 없습니다. id=" + id));
    }
}
