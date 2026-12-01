package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysDeptCreateDto;
import com.ruoyi.system.dto.SysDeptUpdateDto;
import com.ruoyi.system.entity.SysDept;
import com.ruoyi.system.vo.SysDeptVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 部门表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysDeptConverter {

    SysDept toEntity(SysDeptCreateDto item);

    SysDept toEntity(SysDeptUpdateDto item);

    SysDeptVo toVo(SysDept item);

    List<SysDeptVo> toVo(List<SysDept> items);

}