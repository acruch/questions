package com.example.wxlogin.mapper;

import com.example.wxlogin.entity.AnswerRecord;
import com.example.wxlogin.entity.Questionnaire;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 问卷与提交记录数据访问。题目/答案以 JSON 文本整体存取。
 */
@Mapper
public interface SurveyMapper {

    @Insert("INSERT INTO questionnaire " +
            "(title, description, status, questions_json, creator_id, answer_count, " +
            " published_at, created_at, updated_at) VALUES " +
            "(#{title}, #{description}, #{status}, #{questionsJson}, #{creatorId}, #{answerCount}, " +
            " #{publishedAt}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertQuestionnaire(Questionnaire q);

    @Update("UPDATE questionnaire SET " +
            "title = #{title}, description = #{description}, questions_json = #{questionsJson}, " +
            "updated_at = #{updatedAt} WHERE id = #{id}")
    int updateQuestionnaire(Questionnaire q);

    @Update("UPDATE questionnaire SET " +
            "status = #{status}, published_at = #{publishedAt}, updated_at = #{updatedAt} " +
            "WHERE id = #{id}")
    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("publishedAt") LocalDateTime publishedAt,
                     @Param("updatedAt") LocalDateTime updatedAt);

    @Select("SELECT * FROM questionnaire WHERE id = #{id} LIMIT 1")
    Questionnaire findQuestionnaireById(@Param("id") Long id);

    @Select("SELECT * FROM questionnaire WHERE status = 'PUBLISHED' " +
            "ORDER BY published_at DESC, id DESC")
    List<Questionnaire> listPublished();

    @Select("SELECT * FROM questionnaire ORDER BY updated_at DESC, id DESC")
    List<Questionnaire> listAll();

    @Update("UPDATE questionnaire SET answer_count = answer_count + 1 WHERE id = #{id}")
    int incrementAnswerCount(@Param("id") Long id);

    @Insert("INSERT INTO answer_record " +
            "(questionnaire_id, user_id, openid, answers_json, cost_seconds, created_at) VALUES " +
            "(#{questionnaireId}, #{userId}, #{openid}, #{answersJson}, #{costSeconds}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAnswer(AnswerRecord record);

    @Select("SELECT COUNT(1) FROM answer_record " +
            "WHERE questionnaire_id = #{surveyId} AND user_id = #{userId}")
    int countUserAnswer(@Param("surveyId") Long surveyId, @Param("userId") Long userId);

    @Select("SELECT * FROM answer_record WHERE questionnaire_id = #{surveyId} ORDER BY id DESC")
    List<AnswerRecord> listAnswersBySurvey(@Param("surveyId") Long surveyId);

    @Select("SELECT a.*, q.title AS questionnaire_title " +
            "FROM answer_record a LEFT JOIN questionnaire q ON q.id = a.questionnaire_id " +
            "WHERE a.user_id = #{userId} ORDER BY a.id DESC")
    List<AnswerRecord> listAnswersByUser(@Param("userId") Long userId);
}
