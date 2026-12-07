package com.ruoyi.system.converter;

import com.ruoyi.common.mapstruct.CentralConfig;
import com.ruoyi.system.dto.SysNoticeCreateDto;
import com.ruoyi.system.dto.SysNoticeUpdateDto;
import com.ruoyi.system.entity.SysNotice;
import com.ruoyi.system.vo.SysNoticeVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 通知公告表 类型转换器
 *
 * @author haihuoshu
 */
@Mapper(config = CentralConfig.class)
public interface SysNoticeConverter {

    SysNotice toEntity(SysNoticeCreateDto item);

    SysNotice toEntity(SysNoticeUpdateDto item);

    SysNoticeVo toVo(SysNotice item);

    List<SysNoticeVo> toVo(List<SysNotice> items);

}
