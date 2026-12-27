package com.example.wxlogin.dto;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * 管理端新建/编辑问卷请求。
 */
public class SurveySaveRequest {

    /** 更新时携带；新建为空 */
    private Long id;

    @NotBlank(message = "问卷标题不能为空")
    private String title;

    private String description;

    /** 题目数组，结构见 Questionnaire.questionsJson */
    private List<Map<String, Object>> questions;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Map<String, Object>> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Map<String, Object>> questions) {
        this.questions = questions;
    }
}
