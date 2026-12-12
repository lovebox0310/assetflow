package com.assetflow.assets;

import com.assetflow.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 월별 카드 사용 요약 API (§136 B안).
 *
 * <p>카드사별 청구액·같은 기간 거래 반영·미수집을 서버가 계산해 한 응답으로 준다.
 * 프론트는 두 API(명세서·행)를 받아 합치지 않는다.</p>
 */
@RestController
@RequestMapping("/api/v1/assets")
public class CardUsageController {

    private static final Pattern MONTH_PATTERN = Pattern.compile("\\d{4}-(0[1-9]|1[0-2])");

    private final CardUsageService service;

    public CardUsageController(CardUsageService service) {
        this.service = service;
    }

    /**
     * 대시보드 차트용 월 범위 — 카드사 × 본인/가족 금액을 **명세서 기간 기준**으로 돌려준다.
     * 카드내역 화면의 월별 금액과 같은 기준을 쓴다(§136 후속).
     */
    @GetMapping("/card-usage/monthly")
    public ApiResponse<List<CardUsageService.MonthlyRow>> monthly(
            @RequestParam("from") String from, @RequestParam("to") String to) {
        requireMonth(from);
        requireMonth(to);
        if (from.compareTo(to) > 0) {
            throw new IllegalArgumentException("from must be earlier than or equal to to");
        }
        long months = ChronoUnit.MONTHS.between(YearMonth.parse(from), YearMonth.parse(to)) + 1;
        if (months > 36) {
            throw new IllegalArgumentException("range must be 36 months or fewer");
        }
        return new ApiResponse<>("OK", "Card usage monthly loaded", service.monthly(from, to));
    }

    @GetMapping("/card-usage")
    public ApiResponse<CardUsageService.CardUsage> usage(@RequestParam("month") String month) {
        requireMonth(month);
        return new ApiResponse<>("OK", "Card usage loaded", service.compute(month));
    }

    private static void requireMonth(String month) {
        if (!MONTH_PATTERN.matcher(month).matches()) {
            throw new IllegalArgumentException("month must be YYYY-MM");
        }
    }
}
