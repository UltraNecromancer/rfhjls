// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package com.quantization.module.stock.dto;

import java.time.LocalDate;

/**
 * 股票行業分類 DTO。
 */
public record StockIndustryDto(
        Long id,
        String code,
        LocalDate updateDate,
        String codeName,
        String industry,
        String industryClassification
) {
    public static StockIndustryDto from(com.quantization.module.stock.StockIndustryEntity e) {
        return new StockIndustryDto(
                e.getId(),
                e.getCode(),
                e.getUpdateDate(),
                e.getCodeName(),
                e.getIndustry(),
                e.getIndustryClassification()
        );
    }
}
