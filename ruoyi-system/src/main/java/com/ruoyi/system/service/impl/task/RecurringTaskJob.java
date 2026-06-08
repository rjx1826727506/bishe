package com.ruoyi.system.service.impl.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.system.service.task.IBizTaskService;

/**
 * 周期任务自动生成定时任务
 * 每天凌晨1点自动扫描周期父任务，生成当天的子任务
 *
 * @author ruoyi
 */
@Component("recurringTaskJob")
public class RecurringTaskJob
{
    private static final Logger log = LoggerFactory.getLogger(RecurringTaskJob.class);

    @Autowired
    private IBizTaskService taskService;

    public void executeWithNoParams()
    {
        log.info("====== 周期任务自动生成开始 ======");
        try
        {
            taskService.generateRecurringChildTasks();
            log.info("====== 周期任务自动生成完成 ======");
        }
        catch (Exception e)
        {
            log.error("周期任务自动生成异常: {}", e.getMessage(), e);
        }
    }
}
