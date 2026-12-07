package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.dto.SysNoticeCreateDto;
import com.ruoyi.system.dto.SysNoticeUpdateDto;
import com.ruoyi.system.query.SysNoticeQuery;
import com.ruoyi.system.vo.SysNoticeVo;

import javax.validation.Valid;
import java.util.List;

/**
 * 通知公告表 服务层
 *
 * @author haihuoshu
 */
public interface SysNoticeService {

    /**
     * 分页查询公告列表
     *
     * @param query 公告查询参数
     * @return 公告分页对象
     */
    Page<SysNoticeVo> pageNotice(@Valid SysNoticeQuery query);

    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    SysNoticeVo getNotice(Long noticeId);

    /**
     * 新增公告
     *
     * @param dto 公告信息
     */
    void createNotice(@Valid SysNoticeCreateDto dto);

    /**
     * 修改公告
     *
     * @param dto 公告信息
     */
    void updateNotice(@Valid SysNoticeUpdateDto dto);

    /**
     * 批量删除公告
     *
     * @param noticeIds 需要删除的公告ID
     */
    void deleteNotice(List<Long> noticeIds);

}
