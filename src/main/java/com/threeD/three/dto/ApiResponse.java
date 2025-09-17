package com.threeD.three.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@AllArgsConstructor
public class ApiResponse {

    private  String message;
    private Object data;
    private Integer code;
    @Builder.Default
    private String timeStamp = LocalDateTime.now().toString();

    public ApiResponse(){
        this.timeStamp=LocalDateTime.now().toString();
    }

    public ApiResponse(Integer code, String message, Object data) {
        this();
        this.code = code;
        this.message = message;
        this.data = data;
    }

}

