package com.ruoyi.equipment.service;

import java.util.List;
import com.ruoyi.equipment.domain.EquInspectRecord;

/**
 * 检定记录Service接口
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
public interface IEquInspectRecordService 
{
    /**
     * 查询检定记录
     * 
     * @param recordId 检定记录主键
     * @return 检定记录
     */
    public EquInspectRecord selectEquInspectRecordByRecordId(Long recordId);

    /**
     * 查询检定记录列表
     * 
     * @param equInspectRecord 检定记录
     * @return 检定记录集合
     */
    public List<EquInspectRecord> selectEquInspectRecordList(EquInspectRecord equInspectRecord);

    /**
     * 新增检定记录
     * 
     * @param equInspectRecord 检定记录
     * @return 结果
     */
    public int insertEquInspectRecord(EquInspectRecord equInspectRecord);

    /**
     * 修改检定记录
     * 
     * @param equInspectRecord 检定记录
     * @return 结果
     */
    public int updateEquInspectRecord(EquInspectRecord equInspectRecord);

    /**
     * 批量删除检定记录
     * 
     * @param recordIds 需要删除的检定记录主键集合
     * @return 结果
     */
    public int deleteEquInspectRecordByRecordIds(Long[] recordIds);

    /**
     * 删除检定记录信息
     * 
     * @param recordId 检定记录主键
     * @return 结果
     */
    public int deleteEquInspectRecordByRecordId(Long recordId);
    /**
     * 批量导入检定记录
     * 
     * @param recordList 记录列表
     * @param operName 操作者
     * @return 结果
     */
    public String importRecord(List<EquInspectRecord> recordList, String operName);
}
