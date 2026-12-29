package com.report.mapper;

import com.report.entity.Report;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 填报数据访问层
 */
@Mapper
public interface ReportMapper {

    /**
     * 新增填报数据（图片路径、状态、填报人）
     */
    @Insert("INSERT INTO report_data (title, content, image_url, status, user_id) " +
            "VALUES (#{title}, #{content}, #{imageUrl}, #{status}, #{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Report report);

    /**
     * 分页查询填报数据（支持按审核状态过滤，LIMIT 分页）
     */
    @Select("<script>" +
            "SELECT id, title, content, image_url, status, user_id, create_time, update_time " +
            "FROM report_data " +
            "<where>" +
            "  <if test='status != null'>AND status = #{status}</if>" +
            "</where>" +
            "ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<Report> findByPage(@Param("status") Integer status,
                            @Param("offset") int offset,
                            @Param("size") int size);

    /**
     * 统计填报数据总条数（分页总数）
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM report_data " +
            "<where><if test='status != null'>status = #{status}</if></where>" +
            "</script>")
    long count(@Param("status") Integer status);

    /**
     * 审核：更新填报数据的审核状态
     */
    @Update("UPDATE report_data SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    /**
     * 我的填报：按填报人分页查询（移动端「我的填报」使用，支持按状态筛选）
     */
    @Select("<script>" +
            "SELECT id, title, content, image_url, status, user_id, create_time, update_time " +
            "FROM report_data WHERE user_id = #{userId} " +
            "<if test='status != null'>AND status = #{status} </if>" +
            "ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<Report> findByUserIdPage(@Param("userId") int userId,
                                  @Param("status") Integer status,
                                  @Param("offset") int offset,
                                  @Param("size") int size);

    /**
     * 我的填报：统计当前用户的填报总条数
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM report_data WHERE user_id = #{userId} " +
            "<if test='status != null'>AND status = #{status}</if>" +
            "</script>")
    long countByUserId(@Param("userId") int userId, @Param("status") Integer status);

    /**
     * 统计接口：按审核状态分组统计数量（用于状态占比饼图）
     */
    @Select("SELECT status, COUNT(*) AS cnt FROM report_data GROUP BY status")
    List<Map<String, Object>> countByStatus();

    /**
     * 统计接口：按月份统计业务量（用于业务量柱状图 / 趋势折线图）
     */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') AS month, COUNT(*) AS cnt " +
            "FROM report_data GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    List<Map<String, Object>> countByMonth();
}
