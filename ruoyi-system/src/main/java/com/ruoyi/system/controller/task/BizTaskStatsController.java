package com.ruoyi.system.controller.task;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.task.IBizTaskService;

/**
 * 任务统计分析 & 智能推荐
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/task/stats")
public class BizTaskStatsController extends BaseController
{
    @Autowired
    private IBizTaskService taskService;

    /**
     * 统计汇总：总数、按状态、按日期（默认近30天）
     */
    @PreAuthorize("@ss.hasPermi('task:stats:view')")
    @GetMapping("/summary")
    public AjaxResult summary(Integer days)
    {
        int d = (days == null || days <= 0) ? 30 : Math.min(days, 365);
        Long userId = getUserId();

        Map<String, Object> data = new HashMap<>();
        data.put("total", taskService.selectTaskTotalCount(userId));
        data.put("byStatus", taskService.selectTaskCountGroupByStatus(userId));
        data.put("byDate", taskService.selectTaskCountGroupByDate(userId, d));
        data.put("days", d);
        return AjaxResult.success(data);
    }

    /**
     * 智能推荐任务：根据用户历史任务频次推荐常做任务
     */
    @PreAuthorize("@ss.hasPermi('task:stats:view')")
    @GetMapping("/recommend")
    public AjaxResult recommend(Integer limit)
    {
        int l = (limit == null || limit <= 0) ? 5 : Math.min(limit, 20);
        Long userId = getUserId();
        List<Map<String, Object>> recommendations = taskService.selectTopTaskNameFrequency(userId, l);
        return AjaxResult.success(recommendations);
    }
}
