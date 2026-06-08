package com.ruoyi.system.mapper.checkin;

import java.util.List;
import com.ruoyi.system.domain.checkin.BizCheckin;
import org.apache.ibatis.annotations.Param;

/**
 * 打卡记录Mapper接口
 * 
 * @author ruoyi
 */
public interface BizCheckinMapper
{
    /**
     * 查询打卡记录
     * 
     * @param checkinId 打卡记录ID
     * @return 打卡记录
     */
    public BizCheckin selectBizCheckinById(Long checkinId);

    /**
     * 查询打卡记录列表
     * 
     * @param checkin 打卡记录
     * @return 打卡记录集合
     */
    public List<BizCheckin> selectBizCheckinList(BizCheckin checkin);

    /**
     * 根据任务ID查询打卡记录
     * 
     * @param taskId 任务ID
     * @return 打卡记录
     */
    public BizCheckin selectBizCheckinByTaskId(Long taskId);

    /**
     * 查询用户的所有打卡记录
     * 
     * @param userId 用户ID
     * @return 打卡记录列表
     */
    public List<BizCheckin> selectBizCheckinByUserId(Long userId);

    /**
     * 新增打卡记录
     * 
     * @param checkin 打卡记录
     * @return 结果
     */
    public int insertBizCheckin(BizCheckin checkin);

    /**
     * 修改打卡记录
     * 
     * @param checkin 打卡记录
     * @return 结果
     */
    public int updateBizCheckin(BizCheckin checkin);

    /**
     * 删除打卡记录
     * 
     * @param checkinId 打卡记录ID
     * @return 结果
     */
    public int deleteBizCheckinById(Long checkinId);

    /**
     * 批量删除打卡记录
     * 
     * @param checkinIds 需要删除的数据ID
     * @return 结果
     */
    public int deleteBizCheckinByIds(Long[] checkinIds);
}
