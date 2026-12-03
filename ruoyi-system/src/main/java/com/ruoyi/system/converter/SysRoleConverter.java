package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysRoleCreateDto;
import com.ruoyi.system.dto.SysRoleUpdateDto;
import com.ruoyi.system.entity.SysRole;
import com.ruoyi.system.vo.SysRoleVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 角色表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysRoleConverter {

    SysRole toEntity(SysRoleCreateDto item);

    SysRole toEntity(SysRoleUpdateDto item);

    SysRoleVo toVo(SysRole item);

    List<SysRoleVo> toVo(List<SysRole> items);

}