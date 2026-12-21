package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysDictCreateDto;
import com.ruoyi.system.dto.SysDictUpdateDto;
import com.ruoyi.system.entity.SysDict;
import com.ruoyi.system.vo.SysDictVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 字典表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysDictConverter {

    SysDict toEntity(SysDictCreateDto item);

    SysDict toEntity(SysDictUpdateDto item);

    SysDictVo toVo(SysDict item);

    List<SysDictVo> toVo(List<SysDict> list);

}