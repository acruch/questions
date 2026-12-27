package com.example.wxlogin.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

/**
 * 一次问卷提交记录。答案以 answers_json 整体存储：
 * [{"questionId":"q1","type":"radio","value":"A"}]
 * 同一问卷 + 同一用户唯一，实现“每人限答一次”。
 */
public class AnswerRecord {

    private Long id;

    private Long questionnaireId;

    private Long userId;

    private String openid;

    @JsonIgnore
    private String answersJson;

    private Integer costSeconds;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /** 由 answersJson 解析得到的答案数组，不对应数据库列 */
    private Object answers;

    /** 联表查询得到的问卷标题，不对应 answer_record 列 */
    private String questionnaireTitle;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionnaireId() {
        return questionnaireId;
    }

    public void setQuestionnaireId(Long questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getAnswersJson() {
        return answersJson;
    }

    public void setAnswersJson(String answersJson) {
        this.answersJson = answersJson;
    }

    public Integer getCostSeconds() {
        return costSeconds;
    }

    public void setCostSeconds(Integer costSeconds) {
        this.costSeconds = costSeconds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Object getAnswers() {
        return answers;
    }

    public void setAnswers(Object answers) {
        this.answers = answers;
    }

    public String getQuestionnaireTitle() {
        return questionnaireTitle;
    }

    public void setQuestionnaireTitle(String questionnaireTitle) {
        this.questionnaireTitle = questionnaireTitle;
    }
}
