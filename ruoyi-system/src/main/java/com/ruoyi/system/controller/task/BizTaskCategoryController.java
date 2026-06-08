package com.ruoyi.system.controller.task;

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
import com.ruoyi.system.domain.task.BizTaskCategory;
import com.ruoyi.system.service.task.IBizTaskCategoryService;

/**
 * 任务分类
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/task/category")
public class BizTaskCategoryController extends BaseController
{
    @Autowired
    private IBizTaskCategoryService categoryService;

    /**
     * 查询分类列表
     */
    @PreAuthorize("@ss.hasPermi('task:category:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizTaskCategory category)
    {
        category.setUserId(getUserId());
        startPage();
        List<BizTaskCategory> list = categoryService.selectBizTaskCategoryList(category);
        return getDataTable(list);
    }

    /**
     * 获取分类详情
     */
    @PreAuthorize("@ss.hasPermi('task:category:query')")
    @GetMapping(value = "/{categoryId}")
    public AjaxResult getInfo(@PathVariable Long categoryId)
    {
        return success(categoryService.selectBizTaskCategoryById(categoryId));
    }

    /**
     * 新增分类
     */
    @PreAuthorize("@ss.hasPermi('task:category:add')")
    @Log(title = "任务分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody BizTaskCategory category)
    {
        category.setUserId(getUserId());
        category.setCreateBy(getUsername());
        return toAjax(categoryService.insertBizTaskCategory(category));
    }

    /**
     * 修改分类
     */
    @PreAuthorize("@ss.hasPermi('task:category:edit')")
    @Log(title = "任务分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody BizTaskCategory category)
    {
        category.setUserId(getUserId());
        category.setUpdateBy(getUsername());
        return toAjax(categoryService.updateBizTaskCategory(category));
    }

    /**
     * 删除分类
     */
    @PreAuthorize("@ss.hasPermi('task:category:remove')")
    @Log(title = "任务分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{categoryIds}")
    public AjaxResult remove(@PathVariable Long[] categoryIds)
    {
        return toAjax(categoryService.deleteBizTaskCategoryByIds(categoryIds));
    }
}

