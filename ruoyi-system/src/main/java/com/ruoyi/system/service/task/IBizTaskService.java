package com.ruoyi.system.service.task;

import java.util.List;
import com.ruoyi.system.domain.task.BizTask;

/**
 * 任务 服务层
 *
 * @author ruoyi
 */
public interface IBizTaskService
{
    public BizTask selectBizTaskById(Long taskId);

    public List<BizTask> selectBizTaskList(BizTask task);

    public int insertBizTask(BizTask task);

    public int updateBizTask(BizTask task);

    public int deleteBizTaskById(Long taskId);

    public int deleteBizTaskByIds(Long[] taskIds);

    public List<BizTask> selectPendingReminderList(Long userId, Integer limit);

    public int markReminderSent(Long taskId, Long userId);

    public Long selectTaskTotalCount(Long userId);

    public List<java.util.Map<String, Object>> selectTaskCountGroupByStatus(Long userId);

    public List<java.util.Map<String, Object>> selectTaskCountGroupByDate(Long userId, Integer days);

    public List<java.util.Map<String, Object>> selectTopTaskNameFrequency(Long userId, Integer limit);

    /**
     * 查询需要生成周期子任务的父任务
     */
    public List<BizTask> selectRecurringParentTasks();

    /**
     * 查询某父任务今天是否已生成过子任务
     */
    public int countChildTaskToday(Long parentId, Long userId);

    /**
     * 生成周期子任务（由定时任务调用）
     */
    public void generateRecurringChildTasks();

    /**
     * 补偿生成漏掉的周期子任务（启动时调用）
     */
    public void compensateRecurringChildTasks();
}

