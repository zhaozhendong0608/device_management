package com.ruoyi.equipment.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.equipment.domain.EquDevice;

/**
 * 设备台账Mapper接口
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
public interface EquDeviceMapper 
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
     * 删除设备台账
     * 
     * @param deviceId 设备台账主键
     * @return 结果
     */
    public int deleteEquDeviceByDeviceId(Long deviceId);

    /**
     * 批量删除设备台账
     * 
     * @param deviceIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEquDeviceByDeviceIds(Long[] deviceIds);

    /**
     * 查询设备统计数据
     * 
     * @return 统计结果
     */
    public Map<String, Object> selectDeviceStats();
}
