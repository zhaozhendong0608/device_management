package com.ruoyi.equipment.service.impl;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.equipment.domain.EquDevice;
import com.ruoyi.equipment.mapper.EquDeviceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.equipment.mapper.EquInspectRecordMapper;
import com.ruoyi.equipment.domain.EquInspectRecord;
import com.ruoyi.equipment.service.IEquInspectRecordService;

/**
 * 检定记录Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
@Service
public class EquInspectRecordServiceImpl implements IEquInspectRecordService 
{
    @Autowired
    private EquInspectRecordMapper equInspectRecordMapper;

    @Autowired
    private EquDeviceMapper equDeviceMapper;

    /**
     * 查询检定记录
     * 
     * @param recordId 检定记录主键
     * @return 检定记录
     */
    @Override
    public EquInspectRecord selectEquInspectRecordByRecordId(Long recordId)
    {
        return equInspectRecordMapper.selectEquInspectRecordByRecordId(recordId);
    }

    /**
     * 查询检定记录列表
     * 
     * @param equInspectRecord 检定记录
     * @return 检定记录
     */
    @Override
    public List<EquInspectRecord> selectEquInspectRecordList(EquInspectRecord equInspectRecord)
    {
        return equInspectRecordMapper.selectEquInspectRecordList(equInspectRecord);
    }

    /**
     * 新增检定记录
     * 
     * @param equInspectRecord 检定记录
     * @return 结果
     */
    @Override
    @Transactional
    public int insertEquInspectRecord(EquInspectRecord equInspectRecord)
    {
        equInspectRecord.setCreateTime(DateUtils.getNowDate());
        int rows = equInspectRecordMapper.insertEquInspectRecord(equInspectRecord);
        
        // 联动更新设备台账日期与状态
        if (rows > 0 && equInspectRecord.getDeviceId() != null) {
            updateDeviceInspectionInfo(equInspectRecord);
        }
        
        return rows;
    }

    /**
     * 修改检定记录
     * 
     * @param equInspectRecord 检定记录
     * @return 结果
     */
    @Override
    @Transactional
    public int updateEquInspectRecord(EquInspectRecord equInspectRecord)
    {
        equInspectRecord.setUpdateTime(DateUtils.getNowDate());
        return equInspectRecordMapper.updateEquInspectRecord(equInspectRecord);
    }

    /**
     * 批量删除检定记录
     * 
     * @param recordIds 需要删除的检定记录主键
     * @return 结果
     */
    @Override
    public int deleteEquInspectRecordByRecordIds(Long[] recordIds)
    {
        return equInspectRecordMapper.deleteEquInspectRecordByRecordIds(recordIds);
    }

    /**
     * 删除检定记录信息
     * 
     * @param recordId 检定记录主键
     * @return 结果
     */
    @Override
    public int deleteEquInspectRecordByRecordId(Long recordId)
    {
        return equInspectRecordMapper.deleteEquInspectRecordByRecordId(recordId);
    }

    /**
     * 私有方法：根据检定记录更新设备信息
     */
    private void updateDeviceInspectionInfo(EquInspectRecord record) {
        EquDevice device = equDeviceMapper.selectEquDeviceByDeviceId(record.getDeviceId());
        if (device != null) {
            // 只有当检定日期比现有记录晚时才更新（防止补录旧数据覆盖新日期）
            if (device.getLastInspectDate() == null || record.getInspectDate().after(device.getLastInspectDate())) {
                device.setLastInspectDate(record.getInspectDate());
                
                // 计算下次检定日期
                if (record.getNextInspectDate() != null) {
                    device.setNextInspectDate(record.getNextInspectDate());
                } else if (device.getInspectCycle() != null && device.getInspectCycle() > 0) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(record.getInspectDate());
                    cal.add(Calendar.MONTH, device.getInspectCycle());
                    device.setNextInspectDate(cal.getTime());
                }
                
                // 检定完成后，如果结果合格，强制设为正常状态（0）
                if ("0".equals(record.getInspectResult())) {
                    device.setStatus("0");
                }
                
                equDeviceMapper.updateEquDevice(device);
            }
        }
    }

    /**
     * 批量导入检定记录
     */
    @Override
    public String importRecord(List<EquInspectRecord> recordList, String operName)
    {
        if (recordList == null || recordList.isEmpty())
        {
            throw new RuntimeException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        for (EquInspectRecord record : recordList)
        {
            try
            {
                // 校验设备编号
                String deviceSn = record.getDeviceSn();
                EquDevice query = new EquDevice();
                query.setDeviceSn(deviceSn);
                List<EquDevice> devices = equDeviceMapper.selectEquDeviceList(query);
                
                if (devices == null || devices.isEmpty())
                {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "、设备编号 " + deviceSn + " 不存在");
                    continue;
                }
                
                // 绑定设备ID并执行插入（联动逻辑在 insert 方法中）
                record.setDeviceId(devices.get(0).getDeviceId());
                record.setCreateBy(operName);
                this.insertEquInspectRecord(record);
                
                successNum++;
                successMsg.append("<br/>" + successNum + "、设备编号 " + deviceSn + " 导入成功");
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = "<br/>" + failureNum + "、设备编号 " + record.getDeviceSn() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
            }
        }
        
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入部分失败！共 " + failureNum + " 条错误如下：");
            return failureMsg.toString();
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，记录如下：");
        }
        return successMsg.toString();
    }
}
