package com.yun.myproject.member;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record MemberRequest(
        @NotBlank(message = "이메일을 입력해 주세요.")
        @Email(message = "이메일 형식이 아닙니다.")
        @Size(max = 100, message = "이메일은 100자까지 쓸 수 있습니다.")
        String email,

        @NotBlank(message = "닉네임을 입력해 주세요.")
        @Size(max = 50, message = "닉네임은 50자까지 쓸 수 있습니다.")
        String nickname,

        @NotNull(message = "성별을 골라 주세요.")
        Gender gender,

        @NotNull(message = "생년월일을 입력해 주세요.")
        @Past(message = "생년월일은 오늘보다 이전이어야 합니다.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate birthDate,

        // 몸무게가 0이면 운동 시간이 무한대가 되므로 범위를 검사한다
        @NotNull(message = "키를 입력해 주세요.")
        @DecimalMin(value = "100", message = "키는 100cm 이상이어야 합니다.")
        @DecimalMax(value = "250", message = "키는 250cm 이하여야 합니다.")
        Double height,

        @NotNull(message = "몸무게를 입력해 주세요.")
        @DecimalMin(value = "20", message = "몸무게는 20kg 이상이어야 합니다.")
        @DecimalMax(value = "300", message = "몸무게는 300kg 이하여야 합니다.")
        Double weight,

        @NotNull(message = "활동량을 골라 주세요.")
        ActivityLevel activityLevel,

        @NotNull(message = "목표를 골라 주세요.")
        GoalType goalType) {

    public static MemberRequest empty() {
        return new MemberRequest("", "", null, null, null, null, null, null);
    }

    // 수정 화면에 기존 값을 채울 때 쓴다
    public static MemberRequest from(MemberResponse member) {
        return new MemberRequest(member.email(), member.nickname(), member.gender(), member.birthDate(),
                member.height(), member.weight(), member.activityLevel(), member.goalType());
    }

    public Member toEntity() {
        return new Member(email, nickname, gender, birthDate, height, weight, activityLevel, goalType);
    }
}
