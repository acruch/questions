package com.example.wxlogin.controller;

import com.example.wxlogin.common.AdminGuard;
import com.example.wxlogin.common.Result;
import com.example.wxlogin.dto.SurveySaveRequest;
import com.example.wxlogin.entity.AnswerRecord;
import com.example.wxlogin.entity.Questionnaire;
import com.example.wxlogin.service.SurveyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 小程序管理端问卷接口（/api/admin/**，除登录外均需 ADMIN 角色）。
 */
@RestController
@RequestMapping("/api/admin/surveys")
public class AdminSurveyController {

    private final SurveyService surveyService;
    private final AdminGuard adminGuard;

    public AdminSurveyController(SurveyService surveyService, AdminGuard adminGuard) {
        this.surveyService = surveyService;
        this.adminGuard = adminGuard;
    }

    @GetMapping
    public Result<List<Questionnaire>> list(@RequestAttribute("userId") Long userId) {
        adminGuard.require(userId);
        return Result.ok(surveyService.adminList());
    }

    @GetMapping("/{id}")
    public Result<Questionnaire> detail(@RequestAttribute("userId") Long userId,
                                        @PathVariable Long id) {
        adminGuard.require(userId);
        return Result.ok(surveyService.adminDetail(id));
    }

    @PostMapping
    public Result<Questionnaire> create(@RequestAttribute("userId") Long userId,
                                        @Valid @RequestBody SurveySaveRequest request) {
        adminGuard.require(userId);
        return Result.ok(surveyService.create(userId, request));
    }

    @PutMapping("/{id}")
    public Result<Questionnaire> update(@RequestAttribute("userId") Long userId,
                                        @PathVariable Long id,
                                        @Valid @RequestBody SurveySaveRequest request) {
        adminGuard.require(userId);
        return Result.ok(surveyService.update(id, request));
    }

    @PostMapping("/{id}/publish")
    public Result<Questionnaire> publish(@RequestAttribute("userId") Long userId,
                                         @PathVariable Long id) {
        adminGuard.require(userId);
        return Result.ok(surveyService.publish(id));
    }

    @PostMapping("/{id}/offline")
    public Result<Questionnaire> offline(@RequestAttribute("userId") Long userId,
                                         @PathVariable Long id) {
        adminGuard.require(userId);
        return Result.ok(surveyService.offline(id));
    }

    @GetMapping("/{id}/records")
    public Result<List<AnswerRecord>> records(@RequestAttribute("userId") Long userId,
                                              @PathVariable Long id) {
        adminGuard.require(userId);
        return Result.ok(surveyService.records(id));
    }

    @GetMapping("/{id}/stats")
    public Result<Map<String, Object>> stats(@RequestAttribute("userId") Long userId,
                                             @PathVariable Long id) {
        adminGuard.require(userId);
        return Result.ok(surveyService.stats(id));
    }
}
