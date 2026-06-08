package com.ruoyi.system.service.impl.task;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.task.BizTaskCategory;
import com.ruoyi.system.mapper.task.BizTaskCategoryMapper;
import com.ruoyi.system.service.task.IBizTaskCategoryService;

/**
 * 任务分类 服务层实现
 *
 * @author ruoyi
 */
@Service
public class BizTaskCategoryServiceImpl implements IBizTaskCategoryService
{
    @Autowired
    private BizTaskCategoryMapper categoryMapper;

    @Override
    public BizTaskCategory selectBizTaskCategoryById(Long categoryId)
    {
        return categoryMapper.selectBizTaskCategoryById(categoryId);
    }

    @Override
    public List<BizTaskCategory> selectBizTaskCategoryList(BizTaskCategory category)
    {
        return categoryMapper.selectBizTaskCategoryList(category);
    }

    @Override
    public int insertBizTaskCategory(BizTaskCategory category)
    {
        return categoryMapper.insertBizTaskCategory(category);
    }

    @Override
    public int updateBizTaskCategory(BizTaskCategory category)
    {
        return categoryMapper.updateBizTaskCategory(category);
    }

    @Override
    public int deleteBizTaskCategoryById(Long categoryId)
    {
        return categoryMapper.deleteBizTaskCategoryById(categoryId);
    }

    @Override
    public int deleteBizTaskCategoryByIds(Long[] categoryIds)
    {
        return categoryMapper.deleteBizTaskCategoryByIds(categoryIds);
    }
}

