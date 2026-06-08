package com.ruoyi.system.mapper.task;

import java.util.List;
import com.ruoyi.system.domain.task.BizTaskCategory;

/**
 * 任务分类 数据层
 *
 * @author ruoyi
 */
public interface BizTaskCategoryMapper
{
    /**
     * 查询分类
     *
     * @param categoryId 分类ID
     * @return 分类
     */
    public BizTaskCategory selectBizTaskCategoryById(Long categoryId);

    /**
     * 查询分类列表
     *
     * @param category 分类
     * @return 分类集合
     */
    public List<BizTaskCategory> selectBizTaskCategoryList(BizTaskCategory category);

    /**
     * 新增分类
     *
     * @param category 分类
     * @return 结果
     */
    public int insertBizTaskCategory(BizTaskCategory category);

    /**
     * 修改分类
     *
     * @param category 分类
     * @return 结果
     */
    public int updateBizTaskCategory(BizTaskCategory category);

    /**
     * 删除分类
     *
     * @param categoryId 分类ID
     * @return 结果
     */
    public int deleteBizTaskCategoryById(Long categoryId);

    /**
     * 批量删除分类
     *
     * @param categoryIds 需要删除的分类ID
     * @return 结果
     */
    public int deleteBizTaskCategoryByIds(Long[] categoryIds);
}

