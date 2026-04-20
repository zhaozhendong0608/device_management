package com.ruoyi.web.controller.equipment;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.equipment.domain.EquLab;
import com.ruoyi.equipment.service.IEquLabService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 实验室管理Controller
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
@RestController
@RequestMapping("/equipment/lab")
public class EquLabController extends BaseController
{
    @Autowired
    private IEquLabService equLabService;

    /**
     * 查询实验室管理列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:lab:list')")
    @GetMapping("/list")
    public TableDataInfo list(EquLab equLab)
    {
        startPage();
        List<EquLab> list = equLabService.selectEquLabList(equLab);
        return getDataTable(list);
    }

    /**
     * 导出实验室管理列表
     */
    @PreAuthorize("@ss.hasPermi('equipment:lab:export')")
    @Log(title = "实验室管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EquLab equLab)
    {
        List<EquLab> list = equLabService.selectEquLabList(equLab);
        ExcelUtil<EquLab> util = new ExcelUtil<EquLab>(EquLab.class);
        util.exportExcel(response, list, "实验室管理数据");
    }

    /**
     * 获取实验室管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('equipment:lab:query')")
    @GetMapping(value = "/{labId}")
    public AjaxResult getInfo(@PathVariable("labId") Long labId)
    {
        return success(equLabService.selectEquLabByLabId(labId));
    }

    /**
     * 新增实验室管理
     */
    @PreAuthorize("@ss.hasPermi('equipment:lab:add')")
    @Log(title = "实验室管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EquLab equLab)
    {
        return toAjax(equLabService.insertEquLab(equLab));
    }

    /**
     * 修改实验室管理
     */
    @PreAuthorize("@ss.hasPermi('equipment:lab:edit')")
    @Log(title = "实验室管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EquLab equLab)
    {
        return toAjax(equLabService.updateEquLab(equLab));
    }

    /**
     * 删除实验室管理
     */
    @PreAuthorize("@ss.hasPermi('equipment:lab:remove')")
    @Log(title = "实验室管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{labIds}")
    public AjaxResult remove(@PathVariable Long[] labIds)
    {
        return toAjax(equLabService.deleteEquLabByLabIds(labIds));
    }
}
