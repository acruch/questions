package com.example.wxlogin.dto;

import java.util.List;
import java.util.Map;

/**
 * 用户提交问卷答案请求。
 */
public class SurveySubmitRequest {

    /** 答案数组：[{"questionId":"q1","type":"radio","value":"A"}] */
    private List<Map<String, Object>> answers;

    /** 填写耗时（秒），可选 */
    private Integer costSeconds;

    public List<Map<String, Object>> getAnswers() {
        return answers;
    }

    public void setAnswers(List<Map<String, Object>> answers) {
        this.answers = answers;
    }

    public Integer getCostSeconds() {
        return costSeconds;
    }

    public void setCostSeconds(Integer costSeconds) {
        this.costSeconds = costSeconds;
    }
}
