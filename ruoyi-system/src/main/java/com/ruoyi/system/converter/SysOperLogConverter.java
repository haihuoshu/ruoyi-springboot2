package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.entity.SysOperLog;
import com.ruoyi.system.vo.SysOperLogVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 操作日志表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysOperLogConverter {

    SysOperLogVo toVo(SysOperLog item);

    List<SysOperLogVo> toVo(List<SysOperLog> items);

}
