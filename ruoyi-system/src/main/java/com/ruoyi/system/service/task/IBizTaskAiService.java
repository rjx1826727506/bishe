package com.ruoyi.system.service.task;

import com.ruoyi.system.domain.task.BizTask;

/**
 * AI 辅助生成任务（规则版）
 *
 * @author ruoyi
 */
public interface IBizTaskAiService
{
    /**
     * 解析自然语言为任务建议
     */
    public BizTask parseToTask(String text);
}

