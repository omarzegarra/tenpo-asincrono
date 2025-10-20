package com.tenpo.asincrono.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Builder
public record CalcResponse(double result, double percentageUsed, String source) {

    public CalcResponse {
        result = BigDecimal.valueOf(result)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        percentageUsed = BigDecimal.valueOf(percentageUsed)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
