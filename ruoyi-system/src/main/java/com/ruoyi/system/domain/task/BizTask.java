package com.ruoyi.system.domain.task;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 任务 biz_task
 *
 * @author ruoyi
 */
public class BizTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long taskId;

    /** 任务名称 */
    private String taskName;

    /** 任务内容 */
    private String taskContent;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 状态(ToDo/Doing/OverDue/Done) */
    private String status;

    /** 所属用户ID */
    private Long userId;

    /** 分类ID */
    private Long categoryId;

    /** 是否启用提醒(0否1是) */
    private Integer remindEnabled;

    /** 提醒时间(目标时间点) */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date remindTime;

    /** 提前提醒分钟数 */
    private Integer remindAdvanceMinutes;

    /** 是否已产生提醒(0否1是) */
    private Integer remindSent;

    /** 打卡类型(0拍照1位置2全部) */
    private Integer checkinType;

    /** 周期类型(0非周期 1每天 2每周 3每月 4自定义cron) */
    private Integer recurringType;

    /** cron表达式(仅recurring_type=4时使用) */
    private String recurringCron;

    /** 周期父任务ID(子任务指向父) */
    private Long recurringParentId;

    /** 是否启用周期生成(0否1是) */
    private Integer recurringEnabled;

    /** 周期任务结束日期(NULL=无限期) */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date recurringEndDate;

    public Long getTaskId()
    {
        return taskId;
    }

    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public String getTaskName()
    {
        return taskName;
    }

    public void setTaskName(String taskName)
    {
        this.taskName = taskName;
    }

    public String getTaskContent()
    {
        return taskContent;
    }

    public void setTaskContent(String taskContent)
    {
        this.taskContent = taskContent;
    }

    public Date getStartTime()
    {
        return startTime;
    }

    public void setStartTime(Date startTime)
    {
        this.startTime = startTime;
    }

    public Date getEndTime()
    {
        return endTime;
    }

    public void setEndTime(Date endTime)
    {
        this.endTime = endTime;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getCategoryId()
    {
        return categoryId;
    }

    public void setCategoryId(Long categoryId)
    {
        this.categoryId = categoryId;
    }

    public Integer getRemindEnabled()
    {
        return remindEnabled;
    }

    public void setRemindEnabled(Integer remindEnabled)
    {
        this.remindEnabled = remindEnabled;
    }

    public Date getRemindTime()
    {
        return remindTime;
    }

    public void setRemindTime(Date remindTime)
    {
        this.remindTime = remindTime;
    }

    public Integer getRemindAdvanceMinutes()
    {
        return remindAdvanceMinutes;
    }

    public void setRemindAdvanceMinutes(Integer remindAdvanceMinutes)
    {
        this.remindAdvanceMinutes = remindAdvanceMinutes;
    }

    public Integer getRemindSent()
    {
        return remindSent;
    }

    public void setRemindSent(Integer remindSent)
    {
        this.remindSent = remindSent;
    }

    public Integer getCheckinType()
    {
        return checkinType;
    }

    public void setCheckinType(Integer checkinType)
    {
        this.checkinType = checkinType;
    }

    public Integer getRecurringType()
    {
        return recurringType;
    }

    public void setRecurringType(Integer recurringType)
    {
        this.recurringType = recurringType;
    }

    public String getRecurringCron()
    {
        return recurringCron;
    }

    public void setRecurringCron(String recurringCron)
    {
        this.recurringCron = recurringCron;
    }

    public Long getRecurringParentId()
    {
        return recurringParentId;
    }

    public void setRecurringParentId(Long recurringParentId)
    {
        this.recurringParentId = recurringParentId;
    }

    public Integer getRecurringEnabled()
    {
        return recurringEnabled;
    }

    public void setRecurringEnabled(Integer recurringEnabled)
    {
        this.recurringEnabled = recurringEnabled;
    }

    public Date getRecurringEndDate()
    {
        return recurringEndDate;
    }

    public void setRecurringEndDate(Date recurringEndDate)
    {
        this.recurringEndDate = recurringEndDate;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("taskId", getTaskId())
            .append("taskName", getTaskName())
            .append("taskContent", getTaskContent())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .append("status", getStatus())
            .append("userId", getUserId())
            .append("categoryId", getCategoryId())
            .append("remindEnabled", getRemindEnabled())
            .append("remindTime", getRemindTime())
            .append("remindAdvanceMinutes", getRemindAdvanceMinutes())
            .append("remindSent", getRemindSent())
            .append("checkinType", getCheckinType())
            .append("recurringType", getRecurringType())
            .append("recurringCron", getRecurringCron())
            .append("recurringParentId", getRecurringParentId())
            .append("recurringEnabled", getRecurringEnabled())
            .append("recurringEndDate", getRecurringEndDate())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}

