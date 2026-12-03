package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysMenuCreateDto;
import com.ruoyi.system.dto.SysMenuUpdateDto;
import com.ruoyi.system.entity.SysMenu;
import com.ruoyi.system.vo.SysMenuVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 菜单权限表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysMenuConverter {

    SysMenu toEntity(SysMenuCreateDto item);

    SysMenu toEntity(SysMenuUpdateDto item);

    SysMenuVo toVo(SysMenu item);

    List<SysMenuVo> toVo(List<SysMenu> items);

}