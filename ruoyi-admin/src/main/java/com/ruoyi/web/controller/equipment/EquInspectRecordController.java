package com.ruoyi.web.controller.equipment;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.equipment.domain.EquInspectRecord;
import com.ruoyi.equipment.service.IEquInspectRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 检定记录Controller
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
@RestController
@RequestMapping("/equipment/record")
public class EquInspectRecordController extends BaseController
{
    @Autowired
    private IEquInspectRecordService equInspectRecordService;

    /**
     * 查询检定记录列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:record:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquInspectRecord equInspectRecord)
    {
        startPage();
        List<EquInspectRecord> list = equInspectRecordService.selectEquInspectRecordList(equInspectRecord);
        return getDataTable(list);
    }

    /**
     * 导出检定记录列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:record:export')")
    @Log(title = "检定记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EquInspectRecord equInspectRecord)
    {
        List<EquInspectRecord> list = equInspectRecordService.selectEquInspectRecordList(equInspectRecord);
        ExcelUtil<EquInspectRecord> util = new ExcelUtil<EquInspectRecord>(EquInspectRecord.class);
        util.exportExcel(response, list, "检定记录数据");
    }

    /**
     * 导入检定记录
     */
    @Log(title = "检定记录", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('equipment:record:import')")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<EquInspectRecord> util = new ExcelUtil<EquInspectRecord>(EquInspectRecord.class);
        List<EquInspectRecord> recordList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = equInspectRecordService.importRecord(recordList, operName);
        return AjaxResult.success(message);
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<EquInspectRecord> util = new ExcelUtil<EquInspectRecord>(EquInspectRecord.class);
        util.importTemplateExcel(response, "检定记录导入模板");
    }

    /**
     * 获取检定记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('equipment:record:query')")
    @GetMapping(value = "/{recordId}")
    public AjaxResult getInfo(@PathVariable("recordId") Long recordId)
    {
        return AjaxResult.success(equInspectRecordService.selectEquInspectRecordByRecordId(recordId));
    }

    /**
     * 新增检定记录
     */
    @PreAuthorize("@ss.hasPermi('equipment:record:add')")
    @Log(title = "检定记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EquInspectRecord equInspectRecord)
    {
        return toAjax(equInspectRecordService.insertEquInspectRecord(equInspectRecord));
    }

    /**
     * 修改检定记录
     */
    @PreAuthorize("@ss.hasPermi('equipment:record:edit')")
    @Log(title = "检定记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EquInspectRecord equInspectRecord)
    {
        return toAjax(equInspectRecordService.updateEquInspectRecord(equInspectRecord));
    }

    /**
     * 删除检定记录
     */
    @PreAuthorize("@ss.hasPermi('equipment:record:remove')")
    @Log(title = "检定记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{recordIds}")
    public AjaxResult remove(@PathVariable Long[] recordIds)
    {
        return toAjax(equInspectRecordService.deleteEquInspectRecordByRecordIds(recordIds));
    }
}
