package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysUserCreateDto;
import com.ruoyi.system.dto.SysUserImportDto;
import com.ruoyi.system.dto.SysUserUpdateDto;
import com.ruoyi.system.entity.SysUser;
import com.ruoyi.system.vo.SysUserVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;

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

    /**
     * 认证模型（common SysUser）转用户Vo，供个人信息等需要部门/角色回显的场景使用
     *
     * @param item 认证用户模型
     * @return 用户Vo
     */
    @Mapping(target = "id", source = "userId")
    @Mapping(target = "deptName", source = "dept.deptName")
    @Mapping(target = "deptLeader", source = "dept.leader")
    @Mapping(target = "createdTime", source = "createTime")
    SysUserVo toVo(com.ruoyi.common.core.domain.entity.SysUser item);

    /**
     * Date 转 LocalDateTime（按系统默认时区，避免 MapStruct 内置转换使用 UTC 造成时间偏移）
     *
     * @param date 待转换时间
     * @return 本地时间，入参为空时返回 null
     */
    default LocalDateTime toLocalDateTime(Date date) {
        if (Objects.isNull(date)) {
            return null;
        }
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

}