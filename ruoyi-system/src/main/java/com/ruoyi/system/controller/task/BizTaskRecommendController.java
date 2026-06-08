package com.ruoyi.system.controller.task;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.task.BizTask;
import com.ruoyi.system.service.task.IBizTaskService;

/**
 * 智能任务推荐（简单版）
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/task/recommend")
public class BizTaskRecommendController extends BaseController
{
    @Autowired
    private IBizTaskService taskService;

    /**
     * 推荐常做任务（任务名称出现频率Top N）
     */
    @PreAuthorize("@ss.hasPermi('task:recommend:list')")
    @GetMapping("/top")
    public AjaxResult top(Integer limit)
    {
        int n = (limit == null || limit <= 0) ? 10 : Math.min(limit, 50);
        return AjaxResult.success(taskService.selectTopTaskNameFrequency(getUserId(), n));
    }

    /**
     * 自动生成周期任务（简单版）
     *
     * body:
     * - taskName: string
     * - cycleType: daily|weekly|monthly
     * - count: number
     * - firstStartTime: yyyy-MM-dd HH:mm:ss（可选）
     */
    @PreAuthorize("@ss.hasPermi('task:recommend:gen')")
    @Log(title = "周期任务生成", businessType = BusinessType.INSERT)
    @PostMapping("/generatePeriodic")
    public AjaxResult generatePeriodic(@RequestBody Map<String, Object> body)
    {
        String taskName = body == null ? null : String.valueOf(body.get("taskName"));
        taskName = StringUtils.trim(taskName);
        if (StringUtils.isEmpty(taskName) || "null".equalsIgnoreCase(taskName))
        {
            return AjaxResult.error("taskName不能为空");
        }

        String cycleType = body == null ? null : String.valueOf(body.get("cycleType"));
        cycleType = StringUtils.trim(cycleType);
        if (StringUtils.isEmpty(cycleType) || "null".equalsIgnoreCase(cycleType))
        {
            cycleType = "weekly";
        }

        Integer count = null;
        if (body != null && body.get("count") != null)
        {
            try
            {
                count = Integer.parseInt(String.valueOf(body.get("count")));
            }
            catch (Exception ignored)
            {
            }
        }
        int c = (count == null || count <= 0) ? 5 : Math.min(count, 50);

        Date firstStart = null;
        if (body != null && body.get("firstStartTime") != null)
        {
            firstStart = DateUtils.parseDate(body.get("firstStartTime"));
        }
        if (firstStart == null)
        {
            firstStart = DateUtils.getNowDate();
        }

        List<BizTask> tasks = new ArrayList<>();
        LocalDateTime time = LocalDateTime.ofInstant(firstStart.toInstant(), ZoneId.systemDefault());
        for (int i = 0; i < c; i++)
        {
            BizTask t = new BizTask();
            t.setTaskName(taskName);
            t.setTaskContent("周期任务自动生成");
            t.setStatus("ToDo");
            t.setUserId(getUserId());
            t.setCreateBy(getUsername());
            t.setStartTime(Date.from(time.atZone(ZoneId.systemDefault()).toInstant()));
            t.setEndTime(null);
            t.setCategoryId(null);
            t.setRemindEnabled(0);
            t.setRemindAdvanceMinutes(0);
            t.setRemindTime(null);
            t.setRemindSent(0);
            tasks.add(t);

            if ("daily".equalsIgnoreCase(cycleType))
            {
                time = time.plusDays(1);
            }
            else if ("monthly".equalsIgnoreCase(cycleType))
            {
                time = time.plusMonths(1);
            }
            else
            {
                time = time.plusWeeks(1);
            }
        }

        int inserted = 0;
        for (BizTask t : tasks)
        {
            inserted += taskService.insertBizTask(t);
        }
        return AjaxResult.success("已生成" + inserted + "条周期任务");
    }
}

