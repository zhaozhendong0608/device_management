package com.ruoyi.equipment.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 检定记录对象 equ_inspect_record
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
public class EquInspectRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long recordId;

    /** 设备ID */
    private Long deviceId;

    /** 设备编号 */
    @Excel(name = "设备编号")
    private String deviceSn;

    /** 检定日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "检定日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date inspectDate;

    /** 检定单位 */
    @Excel(name = "检定单位")
    private String inspectOrg;

    /** 证书编号 */
    @Excel(name = "证书编号")
    private String certificateNo;

    /** 检定结果（0合格 1不合格） */
    @Excel(name = "检定结果", readConverterExp = "0=合格,1=不合格")
    private String inspectResult;

    /** 证书文件路径 */
    @Excel(name = "证书文件路径")
    private String certificateFile;

    /** 下次检定日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "下次检定日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date nextInspectDate;

    public void setRecordId(Long recordId) 
    {
        this.recordId = recordId;
    }

    public Long getRecordId() 
    {
        return recordId;
    }
    public void setDeviceId(Long deviceId) 
    {
        this.deviceId = deviceId;
    }

    public Long getDeviceId() 
    {
        return deviceId;
    }

    public void setDeviceSn(String deviceSn) 
    {
        this.deviceSn = deviceSn;
    }

    public String getDeviceSn() 
    {
        return deviceSn;
    }
    public void setInspectDate(Date inspectDate) 
    {
        this.inspectDate = inspectDate;
    }

    public Date getInspectDate() 
    {
        return inspectDate;
    }
    public void setInspectOrg(String inspectOrg) 
    {
        this.inspectOrg = inspectOrg;
    }

    public String getInspectOrg() 
    {
        return inspectOrg;
    }
    public void setCertificateNo(String certificateNo) 
    {
        this.certificateNo = certificateNo;
    }

    public String getCertificateNo() 
    {
        return certificateNo;
    }
    public void setInspectResult(String inspectResult) 
    {
        this.inspectResult = inspectResult;
    }

    public String getInspectResult() 
    {
        return inspectResult;
    }
    public void setCertificateFile(String certificateFile) 
    {
        this.certificateFile = certificateFile;
    }

    public String getCertificateFile() 
    {
        return certificateFile;
    }

    public void setNextInspectDate(Date nextInspectDate) 
    {
        this.nextInspectDate = nextInspectDate;
    }

    public Date getNextInspectDate() 
    {
        return nextInspectDate;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("recordId", getRecordId())
            .append("deviceId", getDeviceId())
            .append("inspectDate", getInspectDate())
            .append("inspectOrg", getInspectOrg())
            .append("certificateNo", getCertificateNo())
            .append("inspectResult", getInspectResult())
            .append("certificateFile", getCertificateFile())
            .append("nextInspectDate", getNextInspectDate())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
