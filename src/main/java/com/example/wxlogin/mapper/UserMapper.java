package com.example.wxlogin.mapper;

import com.example.wxlogin.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 用户表数据访问。简单 SQL 使用注解；复杂查询可改用 XML。
 */
@Mapper
public interface UserMapper {

    @Select("SELECT * FROM wx_user WHERE openid = #{openid} LIMIT 1")
    User findByOpenid(@Param("openid") String openid);

    @Select("SELECT * FROM wx_user WHERE id = #{id} LIMIT 1")
    User findById(@Param("id") Long id);

    @Insert("INSERT INTO wx_user " +
            "(openid, unionid, session_key, nickname, avatar_url, last_login_at, created_at, updated_at) " +
            "VALUES " +
            "(#{openid}, #{unionid}, #{sessionKey}, #{nickname}, #{avatarUrl}, " +
            "#{lastLoginAt}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE wx_user SET " +
            "unionid = #{unionid}, " +
            "session_key = #{sessionKey}, " +
            "last_login_at = #{lastLoginAt}, " +
            "updated_at = #{updatedAt} " +
            "WHERE id = #{id}")
    int updateLoginInfo(User user);

    @Update("UPDATE wx_user SET " +
            "nickname = #{nickname}, " +
            "avatar_url = #{avatarUrl}, " +
            "updated_at = #{updatedAt} " +
            "WHERE id = #{id}")
    int updateProfile(User user);

    @Update("UPDATE wx_user SET role = #{role}, updated_at = NOW() WHERE id = #{id}")
    int updateRole(@Param("id") Long id, @Param("role") String role);
}
