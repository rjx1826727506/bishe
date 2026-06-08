package com.ruoyi.system.controller.task;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.task.BizTask;
import com.ruoyi.system.service.task.IBizTaskAiService;
import com.ruoyi.system.service.task.IBizTaskService;

/**
 * AI 辅助生成任务（规则版）
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/task/ai")
public class BizTaskAiController extends BaseController
{
    @Autowired
    private IBizTaskAiService aiService;

    @Autowired
    private IBizTaskService taskService;

    /**
     * 解析自然语言，返回任务建议
     */
    @PreAuthorize("@ss.hasPermi('task:ai:parse')")
    @PostMapping("/parse")
    public AjaxResult parse(@RequestBody Map<String, Object> body)
    {
        String text = getText(body);
        BizTask task = aiService.parseToTask(text);
        return AjaxResult.success(task);
    }

    /**
     * 解析并自动生成任务
     */
    @PreAuthorize("@ss.hasPermi('task:ai:generate')")
    @Log(title = "AI生成任务", businessType = BusinessType.INSERT)
    @PostMapping("/generate")
    public AjaxResult generate(@RequestBody Map<String, Object> body)
    {
        String text = getText(body);
        BizTask task = aiService.parseToTask(text);
        task.setUserId(getUserId());
        task.setCreateBy(getUsername());
        return toAjax(taskService.insertBizTask(task));
    }

    private static String getText(Map<String, Object> body)
    {
        if (body == null)
        {
            return "";
        }
        Object v = body.get("text");
        return v == null ? "" : String.valueOf(v);
    }
}

