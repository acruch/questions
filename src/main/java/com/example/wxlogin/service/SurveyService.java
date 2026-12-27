package com.example.wxlogin.service;

import com.example.wxlogin.common.BizException;
import com.example.wxlogin.dto.SurveySaveRequest;
import com.example.wxlogin.dto.SurveySubmitRequest;
import com.example.wxlogin.entity.AnswerRecord;
import com.example.wxlogin.entity.Questionnaire;
import com.example.wxlogin.mapper.SurveyMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 问卷业务：用户端浏览/提交/我的记录，管理端维护/发布/记录查看。
 * 一期题目与答案用 JSON 存储；统计聚合可在二期拆 answer_item 表后增强。
 */
@Service
public class SurveyService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final String STATUS_OFFLINE = "OFFLINE";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final SurveyMapper surveyMapper;

    public SurveyService(SurveyMapper surveyMapper) {
        this.surveyMapper = surveyMapper;
    }

    // ==================== 用户端 ====================

    public List<Questionnaire> listPublished() {
        List<Questionnaire> list = surveyMapper.listPublished();
        list.forEach(this::enrichQuestionnaire);
        return list;
    }

    public Questionnaire publishedDetail(Long id) {
        Questionnaire q = surveyMapper.findQuestionnaireById(id);
        if (q == null || !STATUS_PUBLISHED.equals(q.getStatus())) {
            throw new BizException(404, "问卷不存在或未发布");
        }
        return enrichQuestionnaire(q);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long submit(Long surveyId, Long userId, String openid, SurveySubmitRequest request) {
        Questionnaire q = surveyMapper.findQuestionnaireById(surveyId);
        if (q == null || !STATUS_PUBLISHED.equals(q.getStatus())) {
            throw new BizException(404, "问卷不存在或未发布");
        }
        if (surveyMapper.countUserAnswer(surveyId, userId) > 0) {
            throw new BizException(409, "你已经提交过该问卷，请勿重复提交");
        }

        AnswerRecord record = new AnswerRecord();
        record.setQuestionnaireId(surveyId);
        record.setUserId(userId);
        record.setOpenid(openid);
        record.setAnswersJson(toJson(request.getAnswers()));
        record.setCostSeconds(request.getCostSeconds());
        record.setCreatedAt(LocalDateTime.now());
        surveyMapper.insertAnswer(record);
        surveyMapper.incrementAnswerCount(surveyId);
        return record.getId();
    }

    public List<AnswerRecord> myRecords(Long userId) {
        List<AnswerRecord> list = surveyMapper.listAnswersByUser(userId);
        list.forEach(this::enrichAnswer);
        return list;
    }

    // ==================== 管理端 ====================

    public List<Questionnaire> adminList() {
        List<Questionnaire> list = surveyMapper.listAll();
        list.forEach(this::enrichQuestionnaire);
        return list;
    }

    public Questionnaire adminDetail(Long id) {
        Questionnaire q = surveyMapper.findQuestionnaireById(id);
        if (q == null) {
            throw new BizException(404, "问卷不存在");
        }
        return enrichQuestionnaire(q);
    }

    @Transactional(rollbackFor = Exception.class)
    public Questionnaire create(Long adminId, SurveySaveRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Questionnaire q = new Questionnaire();
        q.setTitle(request.getTitle().trim());
        q.setDescription(request.getDescription());
        q.setQuestionsJson(toJson(request.getQuestions()));
        q.setStatus(STATUS_DRAFT);
        q.setCreatorId(adminId);
        q.setAnswerCount(0);
        q.setCreatedAt(now);
        q.setUpdatedAt(now);
        surveyMapper.insertQuestionnaire(q);
        return enrichQuestionnaire(q);
    }

    @Transactional(rollbackFor = Exception.class)
    public Questionnaire update(Long id, SurveySaveRequest request) {
        Questionnaire q = surveyMapper.findQuestionnaireById(id);
        if (q == null) {
            throw new BizException(404, "问卷不存在");
        }
        q.setTitle(request.getTitle().trim());
        q.setDescription(request.getDescription());
        q.setQuestionsJson(toJson(request.getQuestions()));
        q.setUpdatedAt(LocalDateTime.now());
        surveyMapper.updateQuestionnaire(q);
        return enrichQuestionnaire(q);
    }

    @Transactional(rollbackFor = Exception.class)
    public Questionnaire publish(Long id) {
        Questionnaire q = adminDetail(id);
        LocalDateTime now = LocalDateTime.now();
        surveyMapper.updateStatus(id, STATUS_PUBLISHED, now, now);
        q.setStatus(STATUS_PUBLISHED);
        q.setPublishedAt(now);
        return q;
    }

    @Transactional(rollbackFor = Exception.class)
    public Questionnaire offline(Long id) {
        Questionnaire q = adminDetail(id);
        LocalDateTime now = LocalDateTime.now();
        surveyMapper.updateStatus(id, STATUS_OFFLINE, q.getPublishedAt(), now);
        q.setStatus(STATUS_OFFLINE);
        q.setUpdatedAt(now);
        return q;
    }

    public List<AnswerRecord> records(Long id) {
        adminDetail(id);
        List<AnswerRecord> list = surveyMapper.listAnswersBySurvey(id);
        list.forEach(this::enrichAnswer);
        return list;
    }

    /**
     * 统计概览骨架：当前返回提交量与题目数量。
     * 二期在此按题型聚合选项分布、评分均值等。
     */
    public Map<String, Object> stats(Long id) {
        Questionnaire q = adminDetail(id);
        Map<String, Object> result = new HashMap<>();
        result.put("questionnaireId", id);
        result.put("title", q.getTitle());
        result.put("answerCount", q.getAnswerCount());
        Object questions = q.getQuestions();
        result.put("questionCount", questions instanceof List ? ((List<?>) questions).size() : 0);
        result.put("note", "选项分布与图表统计将在下一阶段实现");
        return result;
    }

    // ==================== JSON 转换 ====================

    private Questionnaire enrichQuestionnaire(Questionnaire q) {
        if (q != null) {
            q.setQuestions(parseJson(q.getQuestionsJson()));
        }
        return q;
    }

    private AnswerRecord enrichAnswer(AnswerRecord r) {
        if (r != null) {
            r.setAnswers(parseJson(r.getAnswersJson()));
        }
        return r;
    }

    private String toJson(Object value) {
        try {
            return OBJECT_MAPPER.writeValueAsString(value == null ? Collections.emptyList() : value);
        } catch (JsonProcessingException e) {
            throw new BizException(400, "问卷题目或答案格式不正确");
        }
    }

    private Object parseJson(String json) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }
        try {
            return OBJECT_MAPPER.readValue(json, Object.class);
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }
}
