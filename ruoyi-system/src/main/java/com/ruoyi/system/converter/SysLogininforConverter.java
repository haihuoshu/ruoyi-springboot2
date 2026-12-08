package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.entity.SysLogininfor;
import com.ruoyi.system.vo.SysLogininforVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 系统访问记录表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysLogininforConverter {

    SysLogininforVo toVo(SysLogininfor item);

    List<SysLogininforVo> toVo(List<SysLogininfor> items);

}