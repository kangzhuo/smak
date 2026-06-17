package com.smak.app.adapter;

import com.smak.app.calc.dto.CalcResultResponse;

public interface AiServiceAdapter {
    CalcResultResponse generateCalculation(String calcType, Object input);
    // ask方法留到Task 8添加
}
