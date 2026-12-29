package com.report.controller;

import com.report.annotation.OperLog;
import com.report.common.PageResult;
import com.report.common.Result;
import com.report.entity.Report;
import com.report.mapper.ReportMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 填报数据接口：提交（含图片上传）、分页查询、审核、统计
 */
@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Resource
    private ReportMapper reportMapper;

    @Value("${report.upload.dir}")
    private String uploadDir;

    /**
     * 填报提交（含图片上传）
     * 路径：POST /api/report/submit（multipart/form-data）
     * 参数：title、content（文本），file（图片，可选）
     */
    @OperLog(value = "提交填报")
    @PostMapping(value = "/submit", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_FORM_URLENCODED_VALUE})
    public Result<Void> submit(@RequestParam("title") String title,
                               @RequestParam(value = "content", required = false) String content,
                               @RequestParam(value = "file", required = false) MultipartFile file,
                               HttpServletRequest request) {
        // 入参校验：标题不能为空，长度限制
        if (title == null || title.trim().isEmpty()) {
            return Result.fail(400, "填报标题不能为空");
        }
        if (title.length() > 100) {
            return Result.fail(400, "填报标题长度不能超过 100");
        }

        // 处理图片上传：保存到本地目录，记录相对路径
        String imageUrl = "";
        if (file != null && !file.isEmpty()) {
            // 文件类型校验：只允许图片
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.fail(400, "只允许上传图片文件");
            }
            try {
                // 生成唯一文件名，避免覆盖
                String original = file.getOriginalFilename();
                String ext = original != null && original.contains(".")
                        ? original.substring(original.lastIndexOf(".")) : ".jpg";
                String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

                // 相对路径按“项目运行目录”解析为绝对路径，避免 transferTo 落到 Tomcat 临时目录
                File dir = new File(uploadDir);
                if (!dir.isAbsolute()) {
                    dir = new File(System.getProperty("user.dir"), uploadDir);
                }
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                file.transferTo(new File(dir.getAbsoluteFile(), fileName));
                imageUrl = "/uploads/" + fileName;
            } catch (Exception e) {
                return Result.fail(500, "图片上传失败：" + e.getMessage());
            }
        }

        // 保存填报数据，默认状态为待审核（0）
        Report report = new Report();
        report.setTitle(title.trim());
        report.setContent(content);
        report.setImageUrl(imageUrl);
        report.setStatus(0);
        report.setUserId((Integer) request.getAttribute("userId"));
        reportMapper.insert(report);

        return Result.ok();
    }

    /**
     * 分页查询填报数据
     * 路径：GET /api/report/page?pageNum=1&pageSize=10&status=0
     */
    @GetMapping("/page")
    public Result<PageResult<Report>> page(@RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize,
                                           @RequestParam(required = false) Integer status) {
        // 分页参数校验：防止恶意传超大 pageSize
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        int offset = (pageNum - 1) * pageSize;

        List<Report> list = reportMapper.findByPage(status, offset, pageSize);
        long total = reportMapper.count(status);
        return Result.ok(new PageResult<>(total, list));
    }

    /**
     * 我的填报：只查询当前登录用户提交的数据（移动端「我的填报」使用）
     * 路径：GET /api/report/mine?pageNum=1&pageSize=10&status=
     */
    @GetMapping("/mine")
    public Result<PageResult<Report>> mine(@RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize,
                                           @RequestParam(required = false) Integer status,
                                           HttpServletRequest request) {
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        int offset = (pageNum - 1) * pageSize;
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.fail(401, "未登录或 Token 无效");
        }

        List<Report> list = reportMapper.findByUserIdPage(userId, status, offset, pageSize);
        long total = reportMapper.countByUserId(userId, status);
        return Result.ok(new PageResult<>(total, list));
    }

    /**
     * 审核接口（仅管理员）
     * 路径：PUT /api/report/audit/{id}
     * 参数：{ "status": 1 }  1通过 2驳回
     */
    @OperLog(value = "审核填报")
    @PutMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable("id") Integer id,
                              @RequestBody Map<String, Integer> body,
                              HttpServletRequest request) {
        // 权限校验：仅管理员可审核
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return Result.fail(403, "无权限执行审核操作");
        }

        Integer status = body.get("status");
        if (status == null || (status != 1 && status != 2)) {
            return Result.fail(400, "审核状态不合法（1通过 2驳回）");
        }

        reportMapper.updateStatus(id, status);
        return Result.ok();
    }

    /**
     * 统计接口：总量、状态分布、按月业务量（供可视化面板使用）
     * 路径：GET /api/report/stats
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();

        // 状态分布（饼图）
        List<Map<String, Object>> statusList = reportMapper.countByStatus();
        data.put("statusList", statusList);

        // 按月业务量（柱状图 / 折线图）
        List<Map<String, Object>> monthList = reportMapper.countByMonth();
        data.put("monthList", monthList);

        return Result.ok(data);
    }
}
