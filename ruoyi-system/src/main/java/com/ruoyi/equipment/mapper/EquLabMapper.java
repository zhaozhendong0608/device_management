package com.ruoyi.equipment.mapper;

import java.util.List;
import com.ruoyi.equipment.domain.EquLab;

/**
 * 实验室管理Mapper接口
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
public interface EquLabMapper 
{
    /**
     * 查询实验室管理
     * 
     * @param labId 实验室管理主键
     * @return 实验室管理
     */
    public EquLab selectEquLabByLabId(Long labId);

    /**
     * 查询实验室管理列表
     * 
     * @param equLab 实验室管理
     * @return 实验室管理集合
     */
    public List<EquLab> selectEquLabList(EquLab equLab);

    /**
     * 新增实验室管理
     * 
     * @param equLab 实验室管理
     * @return 结果
     */
    public int insertEquLab(EquLab equLab);

    /**
     * 修改实验室管理
     * 
     * @param equLab 实验室管理
     * @return 结果
     */
    public int updateEquLab(EquLab equLab);

    /**
     * 删除实验室管理
     * 
     * @param labId 实验室管理主键
     * @return 结果
     */
    public int deleteEquLabByLabId(Long labId);

    /**
     * 批量删除实验室管理
     * 
     * @param labIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEquLabByLabIds(Long[] labIds);
}
