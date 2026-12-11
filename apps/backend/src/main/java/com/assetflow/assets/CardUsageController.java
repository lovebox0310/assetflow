package com.assetflow.assets;

import com.assetflow.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping("/card-usage")
    public ApiResponse<CardUsageService.CardUsage> usage(@RequestParam("month") String month) {
        if (!MONTH_PATTERN.matcher(month).matches()) {
            throw new IllegalArgumentException("month must be YYYY-MM");
        }
        return new ApiResponse<>("OK", "Card usage loaded", service.compute(month));
    }
}
