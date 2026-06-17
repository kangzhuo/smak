package com.smak.app.lunar;

import com.smak.app.lunar.dto.LunarDateResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class LunarServiceTest {

    private final LunarService service = new LunarService();

    @Test
    public void testGetDateReturnsSameResultForSameDate() {
        LocalDate testDate = LocalDate.of(2026, 6, 17);
        LunarDateResponse first = service.getDate(testDate);
        LunarDateResponse second = service.getDate(testDate);
        assertThat(first).isEqualTo(second);
        assertThat(first.disclaimer()).isEqualTo("黄历内容由规则化 Mock 数据生成，仅供参考。");
    }

    @Test
    public void testGetDateReturnsNonNullData() {
        LocalDate testDate = LocalDate.of(2026, 6, 17);
        LunarDateResponse response = service.getDate(testDate);

        assertThat(response.date()).isEqualTo(testDate);
        assertThat(response.suitable()).isNotEmpty();
        assertThat(response.avoid()).isNotEmpty();
        assertThat(response.hours()).hasSize(12);
        assertThat(response.clashZodiac()).isNotEmpty();
        assertThat(response.disclaimer()).isEqualTo("黄历内容由规则化 Mock 数据生成，仅供参考。");

        response.hours().forEach(hour -> {
            assertThat(hour.timeRange()).isNotEmpty();
            assertThat(hour.zodiac()).isNotEmpty();
            assertThat(hour.level()).isNotEmpty();
            assertThat(hour.suitable()).isNotNull();
            assertThat(hour.avoid()).isNotNull();
        });
    }
}
