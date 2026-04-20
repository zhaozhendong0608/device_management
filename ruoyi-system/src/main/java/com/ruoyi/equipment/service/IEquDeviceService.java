package com.ruoyi.equipment.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.equipment.domain.EquDevice;

/**
 * 设备台账Service接口
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
public interface IEquDeviceService 
{
    /**
     * 查询设备台账
     * 
     * @param deviceId 设备台账主键
     * @return 设备台账
     */
    public EquDevice selectEquDeviceByDeviceId(Long deviceId);

    /**
     * 查询设备台账列表
     * 
     * @param equDevice 设备台账
     * @return 设备台账集合
     */
    public List<EquDevice> selectEquDeviceList(EquDevice equDevice);

    /**
     * 新增设备台账
     * 
     * @param equDevice 设备台账
     * @return 结果
     */
    public int insertEquDevice(EquDevice equDevice);

    /**
     * 修改设备台账
     * 
     * @param equDevice 设备台账
     * @return 结果
     */
    public int updateEquDevice(EquDevice equDevice);

    /**
     * 批量删除设备台账
     * 
     * @param deviceIds 需要删除的设备台账主键集合
     * @return 结果
     */
    public int deleteEquDeviceByDeviceIds(Long[] deviceIds);

    /**
     * 删除设备台账信息
     * 
     * @param deviceId 设备台账主键
     * @return 结果
     */
    public int deleteEquDeviceByDeviceId(Long deviceId);

    /**
     * 更新全量设备生命周期状态（Cron 任务调用）
     */
    public void updateAllDeviceStatus();

    /**
     * 查询设备统计数据 (首页看板用)
     * @return 统计映射
     */
    public Map<String, Object> selectDeviceStats();
}
