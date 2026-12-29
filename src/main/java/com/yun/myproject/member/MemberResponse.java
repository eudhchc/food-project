package com.yun.myproject.member;

import java.time.LocalDate;

public record MemberResponse(Long id, String email, String nickname, Gender gender,
                             LocalDate birthDate, int age,
                             double height, double weight,
                             ActivityLevel activityLevel, GoalType goalType) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getNickname(), member.getGender(),
                member.getBirthDate(), member.ageOn(LocalDate.now()), member.getHeight(), member.getWeight(),
                member.getActivityLevel(), member.getGoalType());
    }
}
