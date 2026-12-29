package com.report.controller;

import com.report.common.PageResult;
import com.report.common.Result;
import com.report.entity.SysOperLog;
import com.report.mapper.OperLogMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 操作日志查询接口（仅管理员，只读，M8）
 */
@RestController
@RequestMapping("/api/operlog")
public class OperLogController {

    @Resource
    private OperLogMapper operLogMapper;

    /**
     * 分页查询操作日志（仅 ADMIN）
     * 路径：GET /api/operlog/page?pageNum=1&pageSize=10&username=&operation=
     */
    @GetMapping("/page")
    public Result<PageResult<SysOperLog>> page(@RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize,
                                               @RequestParam(required = false) String username,
                                               @RequestParam(required = false) String operation,
                                               HttpServletRequest request) {
        // 权限校验：仅管理员可访问
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return Result.fail(403, "无权限访问操作日志");
        }
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        int offset = (pageNum - 1) * pageSize;

        List<SysOperLog> list = operLogMapper.findByPage(username, operation, offset, pageSize);
        long total = operLogMapper.count(username, operation);
        return Result.ok(new PageResult<>(total, list));
    }
}
