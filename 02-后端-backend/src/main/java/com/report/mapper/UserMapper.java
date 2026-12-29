package com.report.mapper;

import com.report.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 用户数据访问层
 */
@Mapper
public interface UserMapper {

    /**
     * 根据账号查询用户（登录校验用，需返回 password 供比对）
     */
    @Select("SELECT id, username, password, role, avatar, email, status, create_time, update_time " +
            "FROM sys_user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    /**
     * 根据主键查询用户（个人中心查询用，不返回 password）
     */
    @Select("SELECT id, username, role, avatar, email, status, create_time, update_time " +
            "FROM sys_user WHERE id = #{id}")
    User findById(@Param("id") Integer id);

    /**
     * 修改个人资料（邮箱）
     */
    @Update("UPDATE sys_user SET email = #{email}, update_time = NOW() WHERE id = #{id}")
    int updateProfile(@Param("id") Integer id, @Param("email") String email);

    /**
     * 更新头像路径
     */
    @Update("UPDATE sys_user SET avatar = #{avatar}, update_time = NOW() WHERE id = #{id}")
    int updateAvatar(@Param("id") Integer id, @Param("avatar") String avatar);

    /**
     * 查询当前密码（MD5），用于修改密码时校验原密码
     */
    @Select("SELECT password FROM sys_user WHERE id = #{id}")
    String findPasswordById(@Param("id") Integer id);

    /**
     * 修改密码（存入新密码的 MD5）
     */
    @Update("UPDATE sys_user SET password = #{password}, update_time = NOW() WHERE id = #{id}")
    int updatePassword(@Param("id") Integer id, @Param("password") String password);
}
