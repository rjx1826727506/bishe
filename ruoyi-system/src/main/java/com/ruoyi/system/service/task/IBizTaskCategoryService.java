package com.ruoyi.system.service.task;

import java.util.List;
import com.ruoyi.system.domain.task.BizTaskCategory;

/**
 * 任务分类 服务层
 *
 * @author ruoyi
 */
public interface IBizTaskCategoryService
{
    public BizTaskCategory selectBizTaskCategoryById(Long categoryId);

    public List<BizTaskCategory> selectBizTaskCategoryList(BizTaskCategory category);

    public int insertBizTaskCategory(BizTaskCategory category);

    public int updateBizTaskCategory(BizTaskCategory category);

    public int deleteBizTaskCategoryById(Long categoryId);

    public int deleteBizTaskCategoryByIds(Long[] categoryIds);
}

