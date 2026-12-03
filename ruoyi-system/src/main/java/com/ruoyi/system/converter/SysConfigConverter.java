package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysConfigCreateDto;
import com.ruoyi.system.dto.SysConfigUpdateDto;
import com.ruoyi.system.entity.SysConfig;
import com.ruoyi.system.vo.SysConfigVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 配置表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysConfigConverter {

    SysConfig toEntity(SysConfigCreateDto item);

    SysConfig toEntity(SysConfigUpdateDto item);

    SysConfigVo toVo(SysConfig item);

    List<SysConfigVo> toVo(List<SysConfig> items);

}
