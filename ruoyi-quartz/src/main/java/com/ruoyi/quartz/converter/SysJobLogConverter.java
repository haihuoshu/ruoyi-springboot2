package com.ruoyi.quartz.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.quartz.entity.SysJobLog;
import com.ruoyi.quartz.vo.SysJobLogVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 定时任务调度日志表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysJobLogConverter {

    SysJobLogVo toVo(SysJobLog item);

    List<SysJobLogVo> toVo(List<SysJobLog> items);

}