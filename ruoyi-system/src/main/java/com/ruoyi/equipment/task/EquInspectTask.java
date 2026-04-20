package com.ruoyi.equipment.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.equipment.service.IEquDeviceService;

/**
 * 设备检定生命周期扫描任务
 * 
 * @author ruoyi
 */
@Component("equInspectTask")
public class EquInspectTask
{
    @Autowired
    private IEquDeviceService equDeviceService;

    /**
     * 扫描并更新所有设备检定状态
     * 建议执行频率：每天 00:00:00
     */
    public void scanAndRefreshStatus()
    {
        equDeviceService.updateAllDeviceStatus();
    }
}
