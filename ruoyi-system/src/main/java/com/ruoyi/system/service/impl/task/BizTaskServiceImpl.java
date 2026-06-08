package com.ruoyi.system.service.impl.task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.task.BizTask;
import com.ruoyi.system.mapper.task.BizTaskMapper;
import com.ruoyi.system.service.task.IBizTaskService;

/**
 * 任务 服务层实现
 *
 * @author ruoyi
 */
@Service
public class BizTaskServiceImpl implements IBizTaskService
{
    private static final Logger log = LoggerFactory.getLogger(BizTaskServiceImpl.class);

    @Autowired
    private BizTaskMapper taskMapper;

    @Override
    public BizTask selectBizTaskById(Long taskId)
    {
        return taskMapper.selectBizTaskById(taskId);
    }

    @Override
    public List<BizTask> selectBizTaskList(BizTask task)
    {
        return taskMapper.selectBizTaskList(task);
    }

    @Override
    public int insertBizTask(BizTask task)
    {
        // 设置默认值，避免数据库 NOT NULL 约束报错
        if (task.getRemindEnabled() == null) {
            task.setRemindEnabled(0);
        }
        if (task.getRemindSent() == null) {
            task.setRemindSent(0);
        }
        if (task.getRemindAdvanceMinutes() == null) {
            task.setRemindAdvanceMinutes(0);
        }
        if (task.getRecurringType() == null) {
            task.setRecurringType(0);
        }
        if (task.getRecurringEnabled() == null) {
            task.setRecurringEnabled(0);
        }
        return taskMapper.insertBizTask(task);
    }

    @Override
    public int updateBizTask(BizTask task)
    {
        // 设置默认值，避免数据库 NOT NULL 约束报错
        if (task.getRemindEnabled() == null) {
            task.setRemindEnabled(0);
        }
        if (task.getRemindSent() == null) {
            task.setRemindSent(0);
        }
        if (task.getRemindAdvanceMinutes() == null) {
            task.setRemindAdvanceMinutes(0);
        }
        if (task.getRecurringType() == null) {
            task.setRecurringType(0);
        }
        if (task.getRecurringEnabled() == null) {
            task.setRecurringEnabled(0);
        }
        return taskMapper.updateBizTask(task);
    }

    @Override
    public int deleteBizTaskById(Long taskId)
    {
        return taskMapper.deleteBizTaskById(taskId);
    }

    @Override
    public int deleteBizTaskByIds(Long[] taskIds)
    {
        return taskMapper.deleteBizTaskByIds(taskIds);
    }

    @Override
    public List<BizTask> selectPendingReminderList(Long userId, Integer limit)
    {
        return taskMapper.selectPendingReminderList(userId, limit);
    }

    @Override
    public int markReminderSent(Long taskId, Long userId)
    {
        return taskMapper.markReminderSent(taskId, userId);
    }

    @Override
    public Long selectTaskTotalCount(Long userId)
    {
        return taskMapper.selectTaskTotalCount(userId);
    }

    @Override
    public List<Map<String, Object>> selectTaskCountGroupByStatus(Long userId)
    {
        return taskMapper.selectTaskCountGroupByStatus(userId);
    }

    @Override
    public List<Map<String, Object>> selectTaskCountGroupByDate(Long userId, Integer days)
    {
        return taskMapper.selectTaskCountGroupByDate(userId, days);
    }

    @Override
    public List<Map<String, Object>> selectTopTaskNameFrequency(Long userId, Integer limit)
    {
        return taskMapper.selectTopTaskNameFrequency(userId, limit);
    }

    @Override
    public List<BizTask> selectRecurringParentTasks()
    {
        return taskMapper.selectRecurringParentTasks();
    }

    @Override
    public int countChildTaskToday(Long parentId, Long userId)
    {
        return taskMapper.countChildTaskToday(parentId, userId);
    }

    @Override
    public void generateRecurringChildTasks()
    {
        List<BizTask> parentTasks = taskMapper.selectRecurringParentTasks();
        if (parentTasks == null || parentTasks.isEmpty())
        {
            return;
        }

        LocalDate today = LocalDate.now();
        for (BizTask parent : parentTasks)
        {
            try
            {
                // 检查是否已超过结束日期
                if (isRecurringExpired(parent, today))
                {
                    // 标记父任务为Done
                    parent.setStatus("Done");
                    parent.setRecurringEnabled(0);
                    taskMapper.updateBizTask(parent);
                    log.info("周期任务已到期，标记完成: parentId={}, endDate={}", parent.getTaskId(), parent.getRecurringEndDate());
                    continue;
                }

                // 检查今天是否已生成过子任务
                int count = taskMapper.countChildTaskToday(parent.getTaskId(), parent.getUserId());
                if (count > 0)
                {
                    continue;
                }

                // 检查今天是否应该生成（根据周期类型判断）
                if (!shouldGenerateOnDate(parent, today))
                {
                    continue;
                }

                // 生成今天的子任务
                createChildTask(parent, today);
            }
            catch (Exception e)
            {
                log.error("生成周期子任务失败: parentId={}, error={}", parent.getTaskId(), e.getMessage());
            }
        }
    }

    /**
     * 启动时补偿：补生成漏掉的周期子任务
     */
    @Override
    public void compensateRecurringChildTasks()
    {
        List<BizTask> parentTasks = taskMapper.selectRecurringParentTasks();
        if (parentTasks == null || parentTasks.isEmpty())
        {
            return;
        }

        LocalDate today = LocalDate.now();
        for (BizTask parent : parentTasks)
        {
            try
            {
                // 检查父任务开始时间
                if (parent.getStartTime() == null)
                {
                    continue;
                }
                LocalDate startDate = parent.getStartTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                // 如果开始时间还没到，不需要补偿
                if (startDate.isAfter(today))
                {
                    continue;
                }

                // 计算结束日期
                LocalDate endDate = today; // 最多补偿到今天
                if (parent.getRecurringEndDate() != null)
                {
                    LocalDate recurringEnd = parent.getRecurringEndDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    if (recurringEnd.isBefore(today))
                    {
                        endDate = recurringEnd;
                    }
                    // 如果已经超过结束日期，标记完成
                    if (recurringEnd.isBefore(today))
                    {
                        parent.setStatus("Done");
                        parent.setRecurringEnabled(0);
                        taskMapper.updateBizTask(parent);
                        continue;
                    }
                }

                // 从开始日期的下一个周期日开始遍历到今天/endDate
                LocalDate current = startDate;
                int generated = 0;
                while (!current.isAfter(endDate))
                {
                    if (shouldGenerateOnDate(parent, current))
                    {
                        // 检查该日期是否已生成子任务
                        int count = taskMapper.countChildTaskByDate(parent.getTaskId(), parent.getUserId(), current.toString());
                        if (count == 0)
                        {
                            createChildTask(parent, current);
                            generated++;
                        }
                    }
                    current = current.plusDays(1);
                }
                if (generated > 0)
                {
                    log.info("补偿生成周期子任务: parentId={}, 生成数量={}", parent.getTaskId(), generated);
                }
            }
            catch (Exception e)
            {
                log.error("补偿周期子任务失败: parentId={}, error={}", parent.getTaskId(), e.getMessage());
            }
        }
    }

    /**
     * 判断周期任务是否已过期
     */
    private boolean isRecurringExpired(BizTask parent, LocalDate today)
    {
        if (parent.getRecurringEndDate() == null)
        {
            return false; // 无限周期
        }
        LocalDate endDate = parent.getRecurringEndDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return today.isAfter(endDate);
    }

    /**
     * 创建子任务
     */
    private void createChildTask(BizTask parent, LocalDate targetDate)
    {
        LocalDateTime nextStart = calculateNextStartTime(parent, targetDate);
        if (nextStart == null)
        {
            return;
        }

        BizTask child = new BizTask();
        child.setTaskName(parent.getTaskName());
        child.setTaskContent(parent.getTaskContent());
        child.setStartTime(Date.from(nextStart.atZone(ZoneId.systemDefault()).toInstant()));
        if (parent.getEndTime() != null && parent.getStartTime() != null)
        {
            long durationMillis = parent.getEndTime().getTime() - parent.getStartTime().getTime();
            child.setEndTime(new Date(child.getStartTime().getTime() + durationMillis));
        }
        else
        {
            child.setEndTime(null);
        }
        child.setStatus("ToDo");
        child.setUserId(parent.getUserId());
        child.setCategoryId(parent.getCategoryId());
        child.setRemindEnabled(parent.getRemindEnabled());
        child.setRemindTime(child.getStartTime());
        child.setRemindAdvanceMinutes(parent.getRemindAdvanceMinutes());
        child.setRemindSent(0);
        child.setCheckinType(parent.getCheckinType());
        child.setRecurringType(0);
        child.setRecurringEnabled(0);
        child.setRecurringParentId(parent.getTaskId());
        child.setCreateBy(parent.getCreateBy());

        taskMapper.insertBizTask(child);
        log.info("已生成周期子任务: parentId={}, childName={}, date={}", parent.getTaskId(), child.getTaskName(), targetDate);
    }

    /**
     * 判断指定日期是否应该生成周期任务
     */
    private boolean shouldGenerateOnDate(BizTask parent, LocalDate targetDate)
    {
        int recurringType = parent.getRecurringType() != null ? parent.getRecurringType() : 0;
        switch (recurringType)
        {
            case 1: // 每天
                return true;
            case 2: // 每周 - 判断目标日期的星期几是否与父任务开始时间的星期几相同
                if (parent.getStartTime() != null)
                {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(parent.getStartTime());
                    int parentDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
                    int targetDayOfWeek = targetDate.getDayOfWeek().getValue() + 1;
                    if (targetDayOfWeek == 8) targetDayOfWeek = 1; // 周日
                    return parentDayOfWeek == targetDayOfWeek;
                }
                return true;
            case 3: // 每月 - 判断目标日期的日是否与父任务开始时间的日相同
                if (parent.getStartTime() != null)
                {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(parent.getStartTime());
                    int parentDay = cal.get(Calendar.DAY_OF_MONTH);
                    int targetDay = targetDate.getDayOfMonth();
                    return parentDay == targetDay;
                }
                return true;
            default:
                return false;
        }
    }

    /**
     * 计算下一次执行时间
     */
    private LocalDateTime calculateNextStartTime(BizTask parent, LocalDate baseDate)
    {
        if (parent.getStartTime() == null)
        {
            return null;
        }
        // 取父任务的时间部分
        Calendar cal = Calendar.getInstance();
        cal.setTime(parent.getStartTime());
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        int second = cal.get(Calendar.SECOND);

        return LocalDateTime.of(baseDate, LocalTime.of(hour, minute, second));
    }
}

