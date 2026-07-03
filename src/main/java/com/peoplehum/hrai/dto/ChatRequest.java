package com.peoplehum.hrai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatRequest {

    @NotBlank(message = "Question must not be blank")
    private String question;
}
