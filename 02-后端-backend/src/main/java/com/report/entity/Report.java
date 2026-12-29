package com.report.entity;

import lombok.Data;

import java.util.Date;

/**
 * 填报数据实体类，对应数据表 report_data
 */
@Data
public class Report {

    private Integer id;
    private String title;
    private String content;
    private String imageUrl;    // 图片路径
    private Integer status;     // 0待审核 1通过 2驳回
    private Integer userId;     // 填报人ID
    private Date createTime;
    private Date updateTime;
}
