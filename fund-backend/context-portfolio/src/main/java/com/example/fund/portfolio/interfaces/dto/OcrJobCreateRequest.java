package com.example.fund.portfolio.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OcrJobCreateRequest {

    @NotBlank
    private String imageUrl;
}
