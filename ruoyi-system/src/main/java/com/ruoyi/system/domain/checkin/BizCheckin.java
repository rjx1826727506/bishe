package com.ruoyi.system.domain.checkin;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 打卡记录 biz_checkin
 * 
 * @author ruoyi
 */
public class BizCheckin extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 打卡ID */
    private Long checkinId;

    /** 关联任务ID */
    private Long taskId;

    /** 打卡用户ID */
    private Long userId;

    /** 任务名称 */
    private String taskName;

    /** 打卡类型(0拍照1位置2全部) */
    private Integer checkinType;

    /** 拍照图片地址 */
    private String photoUrl;

    /** 纬度 */
    private String latitude;

    /** 经度 */
    private String longitude;

    /** 打卡地址 */
    private String address;

    /** 打卡备注 */
    private String remark;

    /** 打卡时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date checkinTime;

    public Long getCheckinId()
    {
        return checkinId;
    }

    public void setCheckinId(Long checkinId)
    {
        this.checkinId = checkinId;
    }

    public Long getTaskId()
    {
        return taskId;
    }

    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getTaskName()
    {
        return taskName;
    }

    public void setTaskName(String taskName)
    {
        this.taskName = taskName;
    }

    public Integer getCheckinType()
    {
        return checkinType;
    }

    public void setCheckinType(Integer checkinType)
    {
        this.checkinType = checkinType;
    }

    public String getPhotoUrl()
    {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl)
    {
        this.photoUrl = photoUrl;
    }

    public String getLatitude()
    {
        return latitude;
    }

    public void setLatitude(String latitude)
    {
        this.latitude = latitude;
    }

    public String getLongitude()
    {
        return longitude;
    }

    public void setLongitude(String longitude)
    {
        this.longitude = longitude;
    }

    public String getAddress()
    {
        return address;
    }

    public void setAddress(String address)
    {
        this.address = address;
    }

    public String getRemark()
    {
        return remark;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public Date getCheckinTime()
    {
        return checkinTime;
    }

    public void setCheckinTime(Date checkinTime)
    {
        this.checkinTime = checkinTime;
    }

    @Override
    public String toString()
    {
        return "BizCheckin{" +
                "checkinId=" + checkinId +
                ", taskId=" + taskId +
                ", userId=" + userId +
                ", checkinType=" + checkinType +
                ", photoUrl='" + photoUrl + '\'' +
                ", latitude='" + latitude + '\'' +
                ", longitude='" + longitude + '\'' +
                ", address='" + address + '\'' +
                ", remark='" + remark + '\'' +
                ", checkinTime=" + checkinTime +
                '}';
    }
}
