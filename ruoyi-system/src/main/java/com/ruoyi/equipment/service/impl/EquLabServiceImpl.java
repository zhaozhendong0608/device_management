package com.ruoyi.equipment.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.equipment.mapper.EquLabMapper;
import com.ruoyi.equipment.domain.EquLab;
import com.ruoyi.equipment.service.IEquLabService;

/**
 * 实验室管理Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-17
 */
@Service
public class EquLabServiceImpl implements IEquLabService 
{
    @Autowired
    private EquLabMapper equLabMapper;

    /**
     * 查询实验室管理
     * 
     * @param labId 实验室管理主键
     * @return 实验室管理
     */
    @Override
    public EquLab selectEquLabByLabId(Long labId)
    {
        return equLabMapper.selectEquLabByLabId(labId);
    }

    /**
     * 查询实验室管理列表
     * 
     * @param equLab 实验室管理
     * @return 实验室管理
     */
    @Override
    public List<EquLab> selectEquLabList(EquLab equLab)
    {
        return equLabMapper.selectEquLabList(equLab);
    }

    /**
     * 新增实验室管理
     * 
     * @param equLab 实验室管理
     * @return 结果
     */
    @Override
    public int insertEquLab(EquLab equLab)
    {
        equLab.setCreateTime(DateUtils.getNowDate());
        return equLabMapper.insertEquLab(equLab);
    }

    /**
     * 修改实验室管理
     * 
     * @param equLab 实验室管理
     * @return 结果
     */
    @Override
    public int updateEquLab(EquLab equLab)
    {
        equLab.setUpdateTime(DateUtils.getNowDate());
        return equLabMapper.updateEquLab(equLab);
    }

    /**
     * 批量删除实验室管理
     * 
     * @param labIds 需要删除的实验室管理主键
     * @return 结果
     */
    @Override
    public int deleteEquLabByLabIds(Long[] labIds)
    {
        return equLabMapper.deleteEquLabByLabIds(labIds);
    }

    /**
     * 删除实验室管理信息
     * 
     * @param labId 实验室管理主键
     * @return 结果
     */
    @Override
    public int deleteEquLabByLabId(Long labId)
    {
        return equLabMapper.deleteEquLabByLabId(labId);
    }
}
