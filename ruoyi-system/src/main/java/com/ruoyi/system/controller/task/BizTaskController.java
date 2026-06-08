package com.ruoyi.system.controller.task;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.task.BizTask;
import com.ruoyi.system.service.task.IBizTaskService;

/**
 * 任务基本管理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/task/task")
public class BizTaskController extends BaseController
{
    @Autowired
    private IBizTaskService taskService;

    /**
     * 查询任务列表（支持按名称模糊、按状态筛选）
     */
    @PreAuthorize("@ss.hasPermi('task:task:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizTask task)
    {
        task.setUserId(getUserId());
        startPage();
        List<BizTask> list = taskService.selectBizTaskList(task);
        return getDataTable(list);
    }

    /**
     * 获取任务详情
     */
    @PreAuthorize("@ss.hasPermi('task:task:query')")
    @GetMapping(value = "/{taskId}")
    public AjaxResult getInfo(@PathVariable Long taskId)
    {
        return success(taskService.selectBizTaskById(taskId));
    }

    /**
     * 新增任务
     */
    @PreAuthorize("@ss.hasPermi('task:task:add')")
    @Log(title = "任务管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody BizTask task)
    {
        task.setUserId(getUserId());
        task.setCreateBy(getUsername());
        if (task.getStatus() == null || task.getStatus().isEmpty())
        {
            task.setStatus("ToDo");
        }
        if (task.getRemindEnabled() == null)
        {
            task.setRemindEnabled(0);
        }
        if (task.getRemindAdvanceMinutes() == null)
        {
            task.setRemindAdvanceMinutes(0);
        }
        if (task.getRemindSent() == null)
        {
            task.setRemindSent(0);
        }
        if (task.getRecurringType() == null)
        {
            task.setRecurringType(0);
        }
        if (task.getRecurringEnabled() == null)
        {
            task.setRecurringEnabled(0);
        }
        return toAjax(taskService.insertBizTask(task));
    }

    /**
     * 修改任务
     */
    @PreAuthorize("@ss.hasPermi('task:task:edit')")
    @Log(title = "任务管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody BizTask task)
    {
        task.setUserId(getUserId());
        task.setUpdateBy(getUsername());
        return toAjax(taskService.updateBizTask(task));
    }

    /**
     * 删除任务
     */
    @PreAuthorize("@ss.hasPermi('task:task:remove')")
    @Log(title = "任务管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable Long[] taskIds)
    {
        return toAjax(taskService.deleteBizTaskByIds(taskIds));
    }

    /**
     * 删除任务（POST方式，兼容移动端uni.request）
     */
    @PreAuthorize("@ss.hasPermi('task:task:remove')")
    @Log(title = "任务管理", businessType = BusinessType.DELETE)
    @PostMapping("/delete/{taskId}")
    public AjaxResult removeByPost(@PathVariable Long taskId)
    {
        return toAjax(taskService.deleteBizTaskById(taskId));
    }

    /**
     * 待提醒任务（到达提醒点后产生系统提醒）
     */
    @PreAuthorize("@ss.hasPermi('task:task:list')")
    @GetMapping("/reminder/pending")
    public AjaxResult pendingReminder(Integer limit)
    {
        int max = (limit == null || limit <= 0) ? 10 : Math.min(limit, 50);
        return success(taskService.selectPendingReminderList(getUserId(), max));
    }

    /**
     * 确认提醒（标记提醒已产生，避免重复弹出）
     */
    @PreAuthorize("@ss.hasPermi('task:task:edit')")
    @PostMapping("/reminder/ack/{taskId}")
    public AjaxResult ackReminder(@PathVariable Long taskId)
    {
        return toAjax(taskService.markReminderSent(taskId, getUserId()));
    }
}

