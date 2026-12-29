package com.yun.myproject.common;

// 지금 데이터 상태와 부딪힐 때 (409). 예: 이메일 중복
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
