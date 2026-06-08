package com.ruoyi.system.controller.checkin;

import java.util.Date;
import java.util.List;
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
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.checkin.BizCheckin;
import com.ruoyi.system.service.checkin.IBizCheckinService;
import com.ruoyi.system.service.task.IBizTaskService;

/**
 * 打卡记录管理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/task/checkin")
public class BizCheckinController extends BaseController
{
    @Autowired
    private IBizCheckinService checkinService;

    @Autowired
    private IBizTaskService taskService;

    /**
     * 查询打卡记录列表
     */
    @PreAuthorize("@ss.hasPermi('task:checkin:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizCheckin checkin)
    {
        startPage();
        List<BizCheckin> list = checkinService.selectBizCheckinList(checkin);
        return getDataTable(list);
    }

    /**
     * 查询当前用户的打卡记录列表
     */
    @GetMapping("/my")
    public AjaxResult myList()
    {
        Long userId = SecurityUtils.getUserId();
        List<BizCheckin> list = checkinService.selectBizCheckinByUserId(userId);
        return success(list);
    }

    /**
     * 根据任务ID查询打卡记录
     */
    @GetMapping("/task/{taskId}")
    public AjaxResult getByTask(@PathVariable Long taskId)
    {
        BizCheckin checkin = checkinService.selectBizCheckinByTaskId(taskId);
        return success(checkin);
    }

    /**
     * 获取打卡记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('task:checkin:query')")
    @GetMapping(value = "/{checkinId}")
    public AjaxResult getInfo(@PathVariable Long checkinId)
    {
        return success(checkinService.selectBizCheckinById(checkinId));
    }

    /**
     * 新增打卡记录并更新任务状态
     */
    @PostMapping
    public AjaxResult add(@Validated @RequestBody BizCheckin checkin)
    {
        // 设置打卡用户
        checkin.setUserId(SecurityUtils.getUserId());
        checkin.setCreateBy(SecurityUtils.getUsername());
        checkin.setCheckinTime(new Date());
        
        // 获取任务名称
        com.ruoyi.system.domain.task.BizTask task = taskService.selectBizTaskById(checkin.getTaskId());
        if (task != null)
        {
            checkin.setTaskName(task.getTaskName());
        }
        
        // 插入打卡记录
        int rows = checkinService.insertBizCheckin(checkin);
        
        if (rows > 0)
        {
            // 更新任务状态为已完成
            com.ruoyi.system.domain.task.BizTask updateTask = new com.ruoyi.system.domain.task.BizTask();
            updateTask.setTaskId(checkin.getTaskId());
            updateTask.setStatus("Done");
            updateTask.setUpdateBy(SecurityUtils.getUsername());
            taskService.updateBizTask(updateTask);
        }
        
        return toAjax(rows);
    }

    /**
     * 修改打卡记录
     */
    @PreAuthorize("@ss.hasPermi('task:checkin:edit')")
    @Log(title = "打卡记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody BizCheckin checkin)
    {
        checkin.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(checkinService.updateBizCheckin(checkin));
    }

    /**
     * 删除打卡记录
     */
    @PreAuthorize("@ss.hasPermi('task:checkin:remove')")
    @Log(title = "打卡记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{checkinIds}")
    public AjaxResult remove(@PathVariable Long[] checkinIds)
    {
        return toAjax(checkinService.deleteBizCheckinByIds(checkinIds));
    }
}
