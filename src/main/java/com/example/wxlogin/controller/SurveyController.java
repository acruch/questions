package com.example.wxlogin.controller;

import com.example.wxlogin.common.Result;
import com.example.wxlogin.dto.SurveySubmitRequest;
import com.example.wxlogin.entity.AnswerRecord;
import com.example.wxlogin.entity.Questionnaire;
import com.example.wxlogin.service.SurveyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 小程序普通用户端问卷接口（需要登录 JWT，由 AuthInterceptor 统一拦截）。
 */
@RestController
@RequestMapping("/api/surveys")
public class SurveyController {

    private final SurveyService surveyService;

    public SurveyController(SurveyService surveyService) {
        this.surveyService = surveyService;
    }

    /** 已发布问卷大厅 */
    @GetMapping
    public Result<List<Questionnaire>> list() {
        return Result.ok(surveyService.listPublished());
    }

    /** 问卷详情（含题目） */
    @GetMapping("/{id}")
    public Result<Questionnaire> detail(@PathVariable Long id) {
        return Result.ok(surveyService.publishedDetail(id));
    }

    /** 提交答案，同一用户同一问卷只能提交一次 */
    @PostMapping("/{id}/submit")
    public Result<Long> submit(@PathVariable Long id,
                               @RequestAttribute("userId") Long userId,
                               @RequestAttribute("openid") String openid,
                               @Valid @RequestBody SurveySubmitRequest request) {
        return Result.ok(surveyService.submit(id, userId, openid, request));
    }

    /** 我的提交记录 */
    @GetMapping("/my/list")
    public Result<List<AnswerRecord>> myRecords(@RequestAttribute("userId") Long userId) {
        return Result.ok(surveyService.myRecords(userId));
    }
}
