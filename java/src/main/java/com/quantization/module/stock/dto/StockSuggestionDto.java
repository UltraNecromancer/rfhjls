// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package com.quantization.module.stock.dto;

/**
 * 股票搜索建議：代碼 + 最新收盤價 + 漲跌幅，用於輸入框自動補全下拉。
 */
public record StockSuggestionDto(
        String code,
        Double closePrice,
        Double pctChange
) {
}
