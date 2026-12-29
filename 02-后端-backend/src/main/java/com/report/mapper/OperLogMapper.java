package com.report.mapper;

import com.report.entity.SysOperLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作日志数据访问层：只提供插入与查询，保证日志只读不可篡改（M8）
 */
@Mapper
public interface OperLogMapper {

    /**
     * 插入一条操作日志（切面调用）
     */
    @Insert("INSERT INTO sys_oper_log " +
            "(user_id, username, operation, method, request_url, request_method, params, ip, status, error_msg, cost_ms, create_time) " +
            "VALUES (#{userId}, #{username}, #{operation}, #{method}, #{requestUrl}, #{requestMethod}, #{params}, #{ip}, #{status}, #{errorMsg}, #{costMs}, #{createTime})")
    int insert(SysOperLog log);

    /**
     * 分页查询日志：可按操作人、操作描述模糊筛选，按时间倒序
     */
    @Select("<script>" +
            "SELECT id, user_id, username, operation, method, request_url, request_method, params, ip, status, error_msg, cost_ms, create_time " +
            "FROM sys_oper_log " +
            "<where>" +
            "  <if test=\"username != null and username != ''\"> AND username LIKE CONCAT('%', #{username}, '%') </if>" +
            "  <if test=\"operation != null and operation != ''\"> AND operation LIKE CONCAT('%', #{operation}, '%') </if>" +
            "</where> " +
            "ORDER BY id DESC LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<SysOperLog> findByPage(@Param("username") String username,
                                @Param("operation") String operation,
                                @Param("offset") int offset,
                                @Param("pageSize") int pageSize);

    /**
     * 统计符合条件的日志总数（分页用）
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_oper_log " +
            "<where>" +
            "  <if test=\"username != null and username != ''\"> AND username LIKE CONCAT('%', #{username}, '%') </if>" +
            "  <if test=\"operation != null and operation != ''\"> AND operation LIKE CONCAT('%', #{operation}, '%') </if>" +
            "</where>" +
            "</script>")
    long count(@Param("username") String username,
               @Param("operation") String operation);
}
