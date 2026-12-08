package com.ruoyi.quartz.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.quartz.dto.SysJobCreateDto;
import com.ruoyi.quartz.dto.SysJobUpdateDto;
import com.ruoyi.quartz.entity.SysJob;
import com.ruoyi.quartz.vo.SysJobVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 定时任务调度表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysJobConverter {

    SysJob toEntity(SysJobCreateDto item);

    SysJob toEntity(SysJobUpdateDto item);

    SysJobVo toVo(SysJob item);

    List<SysJobVo> toVo(List<SysJob> items);

}