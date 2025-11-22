package com.sebin.exception;


// 에러가 발생했을 떄 처리할 모델 클래스

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ErrorResponse {

    private int code;
    private String message;

}
