package com.ruoyi.equipment.service.impl;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.equipment.mapper.EquDeviceMapper;
import com.ruoyi.equipment.domain.EquDevice;
import com.ruoyi.equipment.service.IEquDeviceService;

/**
 * 设备台账Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
@Service
public class EquDeviceServiceImpl implements IEquDeviceService 
{
    @Autowired
    private EquDeviceMapper equDeviceMapper;

    /**
     * 查询设备台账
     * 
     * @param deviceId 设备台账主键
     * @return 设备台账
     */
    @Override
    public EquDevice selectEquDeviceByDeviceId(Long deviceId)
    {
        return equDeviceMapper.selectEquDeviceByDeviceId(deviceId);
    }

    /**
     * 查询设备台账列表
     * 
     * @param equDevice 设备台账
     * @return 设备台账
     */
    @Override
    public List<EquDevice> selectEquDeviceList(EquDevice equDevice)
    {
        return equDeviceMapper.selectEquDeviceList(equDevice);
    }

    /**
     * 新增设备台账
     */
    @Override
    public int insertEquDevice(EquDevice equDevice)
    {
        equDevice.setCreateTime(DateUtils.getNowDate());
        calculateNextInspectDate(equDevice);
        return equDeviceMapper.insertEquDevice(equDevice);
    }

    /**
     * 修改设备台账
     */
    @Override
    public int updateEquDevice(EquDevice equDevice)
    {
        equDevice.setUpdateTime(DateUtils.getNowDate());
        calculateNextInspectDate(equDevice);
        return equDeviceMapper.updateEquDevice(equDevice);
    }

    /**
     * 计算下次检定日期
     */
    private void calculateNextInspectDate(EquDevice equDevice) {
        // 如果已经手动设置了下次检定日期，则尊重手动设置
        if (equDevice.getNextInspectDate() != null) {
            return;
        }

        Integer cycle = equDevice.getInspectCycle();
        if (cycle == null || cycle <= 0) {
            cycle = 12; // 默认 12 个月
        }

        // 基础日期：优先使用“上次检定日期”，否则使用当前日期
        Date baseDate = equDevice.getLastInspectDate();
        if (baseDate == null) {
            baseDate = new Date();
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);
        cal.add(Calendar.MONTH, cycle);
        equDevice.setNextInspectDate(cal.getTime());
    }

    /**
     * 批量删除设备台账
     * 
     * @param deviceIds 需要删除的设备台账主键
     * @return 结果
     */
    @Override
    public int deleteEquDeviceByDeviceIds(Long[] deviceIds)
    {
        return equDeviceMapper.deleteEquDeviceByDeviceIds(deviceIds);
    }

    /**
     * 删除设备台账信息
     * 
     * @param deviceId 设备台账主键
     * @return 结果
     */
    @Override
    public int deleteEquDeviceByDeviceId(Long deviceId)
    {
        return equDeviceMapper.deleteEquDeviceByDeviceId(deviceId);
    }

    /**
     * 更新所有设备状态（Cron 任务调用）
     */
    @Override
    public void updateAllDeviceStatus() {
        List<EquDevice> devices = equDeviceMapper.selectEquDeviceList(new EquDevice());
        Date now = new Date();
        Calendar cal = Calendar.getInstance();
        
        for (EquDevice device : devices) {
            // 排除维修和报废状态
            if ("3".equals(device.getStatus()) || "4".equals(device.getStatus()) || device.getNextInspectDate() == null) {
                continue;
            }
            
            Date nextDate = device.getNextInspectDate();
            long diff = nextDate.getTime() - now.getTime();
            long days = diff / (1000 * 60 * 60 * 24);
            
            String newStatus = "0"; // 正常
            if (diff < 0) {
                newStatus = "2"; // 逾期
            } else if (days <= 30) {
                newStatus = "1"; // 预警
            }
            
            if (!newStatus.equals(device.getStatus())) {
                device.setStatus(newStatus);
                equDeviceMapper.updateEquDevice(device);
            }
        }
    }

    /**
     * 查询设备统计数据
     */
    @Override
    public Map<String, Object> selectDeviceStats()
    {
        return equDeviceMapper.selectDeviceStats();
    }
}
