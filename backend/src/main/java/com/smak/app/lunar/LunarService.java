package com.smak.app.lunar;

import com.smak.app.lunar.dto.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LunarService {

    private static final List<String> ZODIAC_SIGNS = Arrays.asList(
            "鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪"
    );

    private static final List<String> SUITABLE_ACTIONS = Arrays.asList(
            "结婚", "订婚", "安葬", "破土", "动土", "建筑", "祭祀", "祈福", "求嗣", "开光",
            "祈福", "求嗣", "开光", "祭祀", "出行", "旅游", "搬家", "纳财", "交易", "开张",
            "开业", "开市", "挂匾", "纳畜", "养牲", "纳采", "问名", "纳吉", "纳征", "请期",
            "亲迎", "安床", "造床", "修造", "动土", "上梁", "安门", "修坟", "立碑", "安葬",
            "破土", "启攒", "移柩", "入殓", "成服", "除服", "斋醮", "塑绘", "开光", "竖柱",
            "择币", "安机械", "开仓", "出货", "纳财", "纳畜", "牧养", "畋猎", "伐木", "开池",
            "掘井", "修屋", "造屋", "起基", "定磉", "安门", "合脊", "合寿木", "入宅", "安香",
            "纳采", "订盟", "祈福", "求嗣", "开光", "出行", "解除", "拆卸", "修造", "动土",
            "上梁", "安门", "安床", "造床", "修造", "动土", "上梁", "安门", "修坟", "立碑"
    );

    private static final List<String> AVOID_ACTIONS = Arrays.asList(
            "嫁娶", "纳采", "出行", "求财", "开市", "交易", "挂匾", "开仓", "出货", "纳畜",
            "安葬", "破土", "动土", "建筑", "祭祀", "祈福", "求嗣", "开光", "祈福", "求嗣",
            "开光", "祭祀", "出行", "旅游", "搬家", "纳财", "交易", "开张", "开业", "开市",
            "挂匾", "纳畜", "养牲", "纳采", "问名", "纳吉", "纳征", "请期", "亲迎", "安床",
            "造床", "修造", "动土", "上梁", "安门", "修坟", "立碑", "安葬", "破土", "启攒",
            "移柩", "入殓", "成服", "除服", "斋醮", "塑绘", "开光", "竖柱", "择币", "安机械",
            "开仓", "出货", "纳财", "纳畜", "牧养", "畋猎", "伐木", "开池", "掘井", "修屋",
            "造屋", "起基", "定磉", "安门", "合脊", "合寿木", "入宅", "安香", "纳采", "订盟",
            "祈福", "求嗣", "开光", "出行", "解除", "拆卸", "修造", "动土", "上梁", "安门",
            "安床", "造床", "修造", "动土", "上梁", "安门", "修坟", "立碑"
    );

    private static final List<String> FORTUNE_LEVELS = Arrays.asList(
            "吉", "吉", "吉", "吉", "平", "平", "平", "平", "凶", "凶", "凶", "凶"
    );

    private static final List<String> TIME_RANGES = Arrays.asList(
            "23:00-01:00", "01:00-03:00", "03:00-05:00", "05:00-07:00",
            "07:00-09:00", "09:00-11:00", "11:00-13:00", "13:00-15:00",
            "15:00-17:00", "17:00-19:00", "19:00-21:00", "21:00-23:00"
    );

    private static final String DISCLAIMER = "黄历内容由规则化 Mock 数据生成，仅供参考。";

    public LunarDateResponse getDate(LocalDate date) {
        int seed = Math.abs(date.toString().hashCode());

        List<String> suitable = getRandomSubset(SUITABLE_ACTIONS, 3 + seed % 5, seed);
        List<String> avoid = getRandomSubset(AVOID_ACTIONS, 2 + seed % 4, seed + 1);
        String clashZodiac = ZODIAC_SIGNS.get(seed % ZODIAC_SIGNS.size());
        List<HourFortuneResponse> hours = getHourFortunes(seed);

        return new LunarDateResponse(
                date,
                suitable,
                avoid,
                hours,
                clashZodiac,
                DISCLAIMER
        );
    }

    public LunarMonthResponse getMonth(int year, int month) {
        LocalDate firstDay = LocalDate.of(year, month, 1);
        int daysInMonth = firstDay.lengthOfMonth();

        List<LunarMonthDayResponse> days = new ArrayList<>();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = LocalDate.of(year, month, day);
            days.add(getMonthDayResponse(date));
        }

        return new LunarMonthResponse(year, month, days);
    }

    public List<JiriResponse> getJiri(String type, LocalDate startDate, LocalDate endDate) {
        List<JiriResponse> results = new ArrayList<>();
        LocalDate current = startDate;

        while (!current.isAfter(endDate) && results.size() < 10) {
            int seed = Math.abs(current.toString().hashCode());
            if ((seed + type.hashCode()) % 3 == 0) {
                results.add(new JiriResponse(current, type, String.format("今日%s适宜%s", type, getRandomAction(seed))));
            }
            current = current.plusDays(1);
        }

        return results;
    }

    public LocalDate getToday() {
        return LocalDate.now();
    }

    private LunarMonthDayResponse getMonthDayResponse(LocalDate date) {
        int seed = Math.abs(date.toString().hashCode());
        String level = FORTUNE_LEVELS.get(seed % FORTUNE_LEVELS.size());
        List<String> suitable = getRandomSubset(SUITABLE_ACTIONS, 2 + seed % 4, seed);
        List<String> avoid = getRandomSubset(AVOID_ACTIONS, 2 + seed % 3, seed + 1);

        return new LunarMonthDayResponse(date, level, suitable, avoid);
    }

    private List<HourFortuneResponse> getHourFortunes(int seed) {
        List<HourFortuneResponse> hours = new ArrayList<>();
        Random random = new Random(seed);

        for (int i = 0; i < TIME_RANGES.size(); i++) {
            String timeRange = TIME_RANGES.get(i);
            String zodiac = ZODIAC_SIGNS.get((seed + i) % ZODIAC_SIGNS.size());
            String level = FORTUNE_LEVELS.get((seed + i) % FORTUNE_LEVELS.size());
            List<String> suitable = getRandomSubset(SUITABLE_ACTIONS, 1 + random.nextInt(3), random.nextInt());
            List<String> avoid = getRandomSubset(AVOID_ACTIONS, 1 + random.nextInt(2), random.nextInt() + 1);

            hours.add(new HourFortuneResponse(timeRange, zodiac, level, suitable, avoid));
        }

        return hours;
    }

    private List<String> getRandomSubset(List<String> list, int count, int seed) {
        Random random = new Random(seed);
        List<String> shuffled = new ArrayList<>(list);
        for (int i = shuffled.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Collections.swap(shuffled, i, j);
        }
        return shuffled.subList(0, Math.min(count, shuffled.size()));
    }

    private String getRandomAction(int seed) {
        Random random = new Random(seed);
        return SUITABLE_ACTIONS.get(random.nextInt(SUITABLE_ACTIONS.size()));
    }
}
