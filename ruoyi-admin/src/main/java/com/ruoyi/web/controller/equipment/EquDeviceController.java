package com.ruoyi.web.controller.equipment;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.equipment.domain.EquDevice;
import com.ruoyi.equipment.service.IEquDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 设备台账Controller
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
@RestController
@RequestMapping("/equipment/device")
public class EquDeviceController extends BaseController
{
    @Autowired
    private IEquDeviceService equDeviceService;

    /**
     * 查询设备台账列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:device:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquDevice equDevice)
    {
        startPage();
        List<EquDevice> list = equDeviceService.selectEquDeviceList(equDevice);
        return getDataTable(list);
    }

    /**
     * 导出设备台账列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:device:export')")
    @Log(title = "设备台账", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EquDevice equDevice)
    {
        List<EquDevice> list = equDeviceService.selectEquDeviceList(equDevice);
        ExcelUtil<EquDevice> util = new ExcelUtil<EquDevice>(EquDevice.class);
        util.exportExcel(response, list, "设备台账数据");
    }

    /**
     * 获取设备台账详细信息
     */
    @PreAuthorize("@ss.hasPermi('equipment:device:query')")
    @GetMapping(value = "/{deviceId}")
    public AjaxResult getInfo(@PathVariable("deviceId") Long deviceId)
    {
        return AjaxResult.success(equDeviceService.selectEquDeviceByDeviceId(deviceId));
    }

    /**
     * 获取设备统计数据 (首页仪表盘)
     */
    @PreAuthorize("@ss.hasPermi('equipment:device:list')")
    @GetMapping("/stats")
    public AjaxResult getStats()
    {
        return AjaxResult.success(equDeviceService.selectDeviceStats());
    }

    /**
     * 新增设备台账
     */
    @PreAuthorize("@ss.hasPermi('equipment:device:add')")
    @Log(title = "设备台账", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EquDevice equDevice)
    {
        return toAjax(equDeviceService.insertEquDevice(equDevice));
    }

    /**
     * 修改设备台账
     */
    @PreAuthorize("@ss.hasPermi('equipment:device:edit')")
    @Log(title = "设备台账", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EquDevice equDevice)
    {
        return toAjax(equDeviceService.updateEquDevice(equDevice));
    }

    /**
     * 删除设备台账
     */
    @PreAuthorize("@ss.hasPermi('equipment:device:remove')")
    @Log(title = "设备台账", businessType = BusinessType.DELETE)
	@DeleteMapping("/{deviceIds}")
    public AjaxResult remove(@PathVariable Long[] deviceIds)
    {
        return toAjax(equDeviceService.deleteEquDeviceByDeviceIds(deviceIds));
    }
}
