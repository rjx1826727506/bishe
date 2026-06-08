package com.ruoyi.system.mapper.task;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.task.BizTask;

/**
 * 任务 数据层
 *
 * @author ruoyi
 */
public interface BizTaskMapper
{
    /**
     * 查询任务
     *
     * @param taskId 任务ID
     * @return 任务
     */
    public BizTask selectBizTaskById(Long taskId);

    /**
     * 查询任务列表
     *
     * @param task 任务
     * @return 任务集合
     */
    public List<BizTask> selectBizTaskList(BizTask task);

    /**
     * 新增任务
     *
     * @param task 任务
     * @return 结果
     */
    public int insertBizTask(BizTask task);

    /**
     * 修改任务
     *
     * @param task 任务
     * @return 结果
     */
    public int updateBizTask(BizTask task);

    /**
     * 删除任务
     *
     * @param taskId 任务ID
     * @return 结果
     */
    public int deleteBizTaskById(Long taskId);

    /**
     * 批量删除任务
     *
     * @param taskIds 需要删除的任务ID
     * @return 结果
     */
    public int deleteBizTaskByIds(Long[] taskIds);

    /**
     * 查询待提醒任务（到达提醒点后产生系统提醒）
     */
    public List<BizTask> selectPendingReminderList(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 标记任务提醒已产生
     */
    public int markReminderSent(@Param("taskId") Long taskId, @Param("userId") Long userId);

    /**
     * 统计总任务数
     */
    public Long selectTaskTotalCount(@Param("userId") Long userId);

    /**
     * 按状态统计
     */
    public List<Map<String, Object>> selectTaskCountGroupByStatus(@Param("userId") Long userId);

    /**
     * 按日期统计（默认使用创建时间）
     */
    public List<Map<String, Object>> selectTaskCountGroupByDate(@Param("userId") Long userId, @Param("days") Integer days);

    /**
     * 常做任务推荐（任务名称出现频率）
     */
    public List<Map<String, Object>> selectTopTaskNameFrequency(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 查询需要生成周期子任务的父任务
     */
    public List<BizTask> selectRecurringParentTasks();

    /**
     * 查询某父任务今天是否已生成过子任务
     */
    public int countChildTaskToday(@Param("parentId") Long parentId, @Param("userId") Long userId);

    /**
     * 查询某父任务在指定日期是否已生成过子任务（补偿用）
     */
    public int countChildTaskByDate(@Param("parentId") Long parentId, @Param("userId") Long userId, @Param("targetDate") String targetDate);
}

