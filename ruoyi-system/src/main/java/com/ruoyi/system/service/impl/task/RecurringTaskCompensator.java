package com.ruoyi.system.service.impl.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.ruoyi.system.service.task.IBizTaskService;

/**
 * 应用启动时补偿生成漏掉的周期子任务
 *
 * @author ruoyi
 */
@Component
public class RecurringTaskCompensator implements CommandLineRunner
{
    private static final Logger log = LoggerFactory.getLogger(RecurringTaskCompensator.class);

    @Autowired
    private IBizTaskService taskService;

    @Override
    public void run(String... args) throws Exception
    {
        log.info("====== 启动时补偿周期任务开始 ======");
        try
        {
            taskService.compensateRecurringChildTasks();
            log.info("====== 启动时补偿周期任务完成 ======");
        }
        catch (Exception e)
        {
            log.error("启动时补偿周期任务异常: {}", e.getMessage(), e);
        }
    }
}
