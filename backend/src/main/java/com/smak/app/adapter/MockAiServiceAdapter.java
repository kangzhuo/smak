package com.smak.app.adapter;

import com.smak.app.calc.dto.CalcResultResponse;
import com.smak.app.calc.dto.CalcSectionResponse;
import com.smak.app.calc.dto.LuckyTipsResponse;
import com.smak.app.chat.dto.ChatAnswerResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class MockAiServiceAdapter implements AiServiceAdapter {

    @Override
    public CalcResultResponse generateCalculation(String calcType, Object input) {
        return switch (calcType.toUpperCase()) {
            case "BAZI" -> generateBaziResult();
            case "CONSTELLATION" -> generateConstellationResult();
            case "TAROT" -> generateTarotResult();
            case "NAME" -> generateNameResult();
            case "ZODIAC" -> generateZodiacResult();
            case "CHARACTER" -> generateCharacterResult();
            default -> generateDefaultResult();
        };
    }

    private CalcResultResponse generateBaziResult() {
        return new CalcResultResponse(
            "八字测算结果：您的命格中正平和，中年后事业有成",
            85,
            List.of(
                new CalcSectionResponse("年柱", "代表祖上与早年运势"),
                new CalcSectionResponse("月柱", "代表父母与青年运势"),
                new CalcSectionResponse("日柱", "代表自己与中年运势"),
                new CalcSectionResponse("时柱", "代表子女与晚年运势")
            ),
            List.of("建议多行善事积累福报", "宜稳中求进，不宜冒险"), "注意养生调理"),
            new LuckyTipsResponse("蓝色", "8", "东方"),
            "本结果仅供娱乐参考，不构成任何建议"
        );
    }

    private CalcResultResponse generateConstellationResult() {
        return new CalcResultResponse(
            "星座运势：本周运势上佳，桃花运旺盛",
            88,
            List.of(
                new CalcSectionResponse("爱情运", "单身者有望遇到心仪对象"),
                new CalcSectionResponse("事业运", "工作上会有贵人相助"),
                new CalcSectionResponse("财运", "财运平稳，不宜投机")
            ),
            List.of("把握机会主动出击", "保持乐观心态"),
            new LuckyTipsResponse("粉色", "6", "南方"),
            "本结果仅供娱乐参考，不构成任何建议"
        );
    }

    private CalcResultResponse generateTarotResult() {
        return new CalcResultResponse(
            "塔罗牌阵显示：正位太阳，象征光明与希望",
            92,
            List.of(
                new CalcSectionResponse("过去", "经历了一些困难但已度过"),
                new CalcSectionResponse("现在", "正处于上升期"),
                new CalcSectionResponse("未来", "前景光明")
            ),
            List.of("保持积极向上的心态", "抓住机遇迎接挑战"),
            new LuckyTipsResponse("金色", "1", "正南方"),
            "本结果仅供娱乐参考，不构成任何建议"
        );
    }

    private CalcResultResponse generateNameResult() {
        return new CalcResultResponse(
            "姓名测算：名字音律和谐，寓意美好",
            82,
            List.of(
                new CalcSectionResponse("天格", "祖荫庇护，基础稳固"),
                new CalcSectionResponse("人格", "主运吉祥，事业可期"),
                new CalcSectionResponse("地格", "家庭和睦，子女贤孝"),
                new CalcSectionResponse("总格", "晚景荣华，福禄双全")
            ),
            List.of("名字很好，可以使用", "注意培养品德"),
            new LuckyTipsResponse("紫色", "9", "北方"),
            "本结果仅供娱乐参考，不构成任何建议"
        );
    }

    private CalcResultResponse generateZodiacResult() {
        return new CalcResultResponse(
            "生肖运程：今年整体运势不错，有贵人相助",
            78,
            List.of(
                new CalcSectionResponse("事业", "工作顺利，有望升职"),
                new CalcSectionResponse("感情", "感情和睦，单身者可脱单"),
                new CalcSectionResponse("健康", "身体健康，注意锻炼")
            ),
            List.of("保持谦逊低调", "多与家人朋友相聚"),
            new LuckyTipsResponse("绿色", "3", "东南方"),
            "本结果仅供娱乐参考，不构成任何建议"
        );
    }

    private CalcResultResponse generateCharacterResult() {
        return new CalcResultResponse(
            "测字结果：此字结构稳正，预示基础牢靠，事业有成",
            86,
            List.of(
                new CalcSectionResponse("字形解析", "字形端正，为人正直"),
                new CalcSectionResponse("字义解读", "寓意吉祥，前程似锦"),
                new CalcSectionResponse("运势指引", "循序渐进，水到渠成")
            ),
            List.of("保持本心，坚持正道", "踏实努力，终有回报"),
            new LuckyTipsResponse("黄色", "5", "中央"),
            "本结果仅供娱乐参考，不构成任何建议"
        );
    }

    private CalcResultResponse generateDefaultResult() {
        return new CalcResultResponse(
            "测算完成，结果平稳",
            70,
            List.of(new CalcSectionResponse("综述", "运势平稳，宜守不宜攻")),
            List.of("保持现状，静待时机"),
            new LuckyTipsResponse("白色", "4", "西方"),
            "本结果仅供娱乐参考，不构成任何建议"
        );
    }

    @Override
    public ChatAnswerResponse ask(String question) {
        String answer = "根据命理分析，您所询问的事情需要综合考虑天时地利人和。" +
            "建议您保持积极心态，谨慎行事，定会有所收获。" +
            "本结果仅供娱乐参考，不构成任何建议。";

        List<String> sources = List.of(
            "《周易》",
            "《三命通会》",
            "《渊海子平》"
        );

        List<String> relatedQuestions = List.of(
            "明天适合做什么？",
            "近期财运如何？",
            "有什么需要注意的事项？"
        );

        return new ChatAnswerResponse(
            answer,
            sources,
            relatedQuestions,
            LocalDateTime.now()
        );
    }
}
