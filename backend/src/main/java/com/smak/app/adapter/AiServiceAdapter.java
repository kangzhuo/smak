package com.smak.app.adapter;

import com.smak.app.calc.dto.CalcResultResponse;
import com.smak.app.chat.dto.ChatAnswerResponse;

public interface AiServiceAdapter {
    CalcResultResponse generateCalculation(String calcType, Object input);
    ChatAnswerResponse ask(String question);
}
