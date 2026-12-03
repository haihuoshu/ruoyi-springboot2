package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysPostCreateDto;
import com.ruoyi.system.dto.SysPostUpdateDto;
import com.ruoyi.system.entity.SysPost;
import com.ruoyi.system.vo.SysPostVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 岗位表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysPostConverter {

    SysPost toEntity(SysPostCreateDto item);

    SysPost toEntity(SysPostUpdateDto item);

    SysPostVo toVo(SysPost item);

    List<SysPostVo> toVo(List<SysPost> items);

}