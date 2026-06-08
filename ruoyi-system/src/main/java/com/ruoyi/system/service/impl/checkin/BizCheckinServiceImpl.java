package com.ruoyi.system.service.impl.checkin;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.checkin.BizCheckinMapper;
import com.ruoyi.system.domain.checkin.BizCheckin;
import com.ruoyi.system.service.checkin.IBizCheckinService;

/**
 * 打卡记录Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class BizCheckinServiceImpl implements IBizCheckinService
{
    @Autowired
    private BizCheckinMapper checkinMapper;

    /**
     * 查询打卡记录
     * 
     * @param checkinId 打卡记录ID
     * @return 打卡记录
     */
    @Override
    public BizCheckin selectBizCheckinById(Long checkinId)
    {
        return checkinMapper.selectBizCheckinById(checkinId);
    }

    /**
     * 查询打卡记录列表
     * 
     * @param checkin 打卡记录
     * @return 打卡记录
     */
    @Override
    public List<BizCheckin> selectBizCheckinList(BizCheckin checkin)
    {
        return checkinMapper.selectBizCheckinList(checkin);
    }

    /**
     * 根据任务ID查询打卡记录
     * 
     * @param taskId 任务ID
     * @return 打卡记录
     */
    @Override
    public BizCheckin selectBizCheckinByTaskId(Long taskId)
    {
        return checkinMapper.selectBizCheckinByTaskId(taskId);
    }

    /**
     * 查询用户的所有打卡记录
     * 
     * @param userId 用户ID
     * @return 打卡记录列表
     */
    @Override
    public List<BizCheckin> selectBizCheckinByUserId(Long userId)
    {
        return checkinMapper.selectBizCheckinByUserId(userId);
    }

    /**
     * 新增打卡记录
     * 
     * @param checkin 打卡记录
     * @return 结果
     */
    @Override
    public int insertBizCheckin(BizCheckin checkin)
    {
        return checkinMapper.insertBizCheckin(checkin);
    }

    /**
     * 修改打卡记录
     * 
     * @param checkin 打卡记录
     * @return 结果
     */
    @Override
    public int updateBizCheckin(BizCheckin checkin)
    {
        return checkinMapper.updateBizCheckin(checkin);
    }

    /**
     * 删除打卡记录
     * 
     * @param checkinId 打卡记录ID
     * @return 结果
     */
    @Override
    public int deleteBizCheckinById(Long checkinId)
    {
        return checkinMapper.deleteBizCheckinById(checkinId);
    }

    /**
     * 批量删除打卡记录
     * 
     * @param checkinIds 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteBizCheckinByIds(Long[] checkinIds)
    {
        return checkinMapper.deleteBizCheckinByIds(checkinIds);
    }
}
