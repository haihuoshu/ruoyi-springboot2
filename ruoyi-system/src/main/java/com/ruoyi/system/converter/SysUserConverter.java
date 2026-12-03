package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysUserCreateDto;
import com.ruoyi.system.dto.SysUserImportDto;
import com.ruoyi.system.dto.SysUserUpdateDto;
import com.ruoyi.system.entity.SysUser;
import com.ruoyi.system.vo.SysUserVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 用户表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysUserConverter {

    SysUser toEntity(SysUserCreateDto item);

    SysUser toEntity(SysUserUpdateDto item);

    SysUser toEntity(SysUserImportDto item);

    SysUserVo toVo(SysUser item);

    List<SysUserVo> toVo(List<SysUser> items);

}