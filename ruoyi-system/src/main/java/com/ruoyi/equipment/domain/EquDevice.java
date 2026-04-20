package com.ruoyi.equipment.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 设备台账对象 equ_device
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
public class EquDevice extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 设备ID */
    private Long deviceId;

    /** 设备名称 */
    @Excel(name = "设备名称")
    private String deviceName;

    /** 设备型号 */
    @Excel(name = "设备型号")
    private String deviceModel;

    /** 院内编号 */
    @Excel(name = "院内编号")
    private String deviceSn;

    /** 出厂编号 */
    @Excel(name = "出厂编号")
    private String factorySn;

    /** 设备分类 */
    @Excel(name = "设备分类")
    private String deviceType;

    /** 归属实验室ID */
    @Excel(name = "归属实验室ID")
    private Long labId;

    /** 实验室名称 */
    @Excel(name = "归属实验室")
    private String labName;

    /** 上次检定日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "上次检定日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date lastInspectDate;

    /** 检定周期(月) */
    @Excel(name = "检定周期(月)")
    private Integer inspectCycle;

    /** 下次检定日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "下次检定日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date nextInspectDate;

    /** 状态（0正常 1预警 2逾期 3维修 4报废） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=预警,2=逾期,3=维修,4=报废")
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    public void setDeviceId(Long deviceId) 
    {
        this.deviceId = deviceId;
    }

    public Long getDeviceId() 
    {
        return deviceId;
    }
    public void setDeviceName(String deviceName) 
    {
        this.deviceName = deviceName;
    }

    public String getDeviceName() 
    {
        return deviceName;
    }
    public void setDeviceModel(String deviceModel) 
    {
        this.deviceModel = deviceModel;
    }

    public String getDeviceModel() 
    {
        return deviceModel;
    }
    public void setDeviceSn(String deviceSn) 
    {
        this.deviceSn = deviceSn;
    }

    public String getDeviceSn() 
    {
        return deviceSn;
    }
    public void setFactorySn(String factorySn) 
    {
        this.factorySn = factorySn;
    }

    public String getFactorySn() 
    {
        return factorySn;
    }
    public void setDeviceType(String deviceType) 
    {
        this.deviceType = deviceType;
    }

    public String getDeviceType() 
    {
        return deviceType;
    }
    public void setLabId(Long labId) 
    {
        this.labId = labId;
    }

    public Long getLabId() 
    {
        return labId;
    }

    public void setLabName(String labName) 
    {
        this.labName = labName;
    }

    public String getLabName() 
    {
        return labName;
    }
    public void setLastInspectDate(Date lastInspectDate) 
    {
        this.lastInspectDate = lastInspectDate;
    }

    public Date getLastInspectDate() 
    {
        return lastInspectDate;
    }
    public void setInspectCycle(Integer inspectCycle) 
    {
        this.inspectCycle = inspectCycle;
    }

    public Integer getInspectCycle() 
    {
        return inspectCycle;
    }
    public void setNextInspectDate(Date nextInspectDate) 
    {
        this.nextInspectDate = nextInspectDate;
    }

    public Date getNextInspectDate() 
    {
        return nextInspectDate;
    }
    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }
    public void setDelFlag(String delFlag) 
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag() 
    {
        return delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("deviceId", getDeviceId())
            .append("deviceName", getDeviceName())
            .append("deviceModel", getDeviceModel())
            .append("deviceSn", getDeviceSn())
            .append("factorySn", getFactorySn())
            .append("deviceType", getDeviceType())
            .append("labId", getLabId())
            .append("lastInspectDate", getLastInspectDate())
            .append("inspectCycle", getInspectCycle())
            .append("nextInspectDate", getNextInspectDate())
            .append("status", getStatus())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
