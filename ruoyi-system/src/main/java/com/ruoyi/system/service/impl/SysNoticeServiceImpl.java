package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.converter.SysNoticeConverter;
import com.ruoyi.system.dto.SysNoticeCreateDto;
import com.ruoyi.system.dto.SysNoticeUpdateDto;
import com.ruoyi.system.entity.SysNotice;
import com.ruoyi.system.mapper.SysNoticeMapper;
import com.ruoyi.system.query.SysNoticeQuery;
import com.ruoyi.system.service.ISysNoticeReadService;
import com.ruoyi.system.service.SysNoticeService;
import com.ruoyi.system.vo.SysNoticeVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 通知公告表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysNoticeServiceImpl implements SysNoticeService {

    @Resource
    private SysNoticeConverter sysNoticeConverter;
    @Resource
    private SysNoticeMapper sysNoticeMapper;
    @Resource
    private ISysNoticeReadService sysNoticeReadService;

    /**
     * 分页查询公告列表
     *
     * @param query 公告查询参数
     * @return 公告分页对象
     */
    @Override
    public Page<SysNoticeVo> pageNotice(SysNoticeQuery query) {
        return sysNoticeMapper.selectPageByQuery(query)
                .map(sysNoticeConverter::toVo);
    }

    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    @Override
    public SysNoticeVo getNotice(Long noticeId) {
        SysNotice notice = this.validateNoticeExists(noticeId);
        return sysNoticeConverter.toVo(notice);
    }

    /**
     * 新增公告
     *
     * @param dto 公告信息
     */
    @Override
    public void createNotice(SysNoticeCreateDto dto) {
        SysNotice entity = sysNoticeConverter.toEntity(dto);
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), UserConstants.NORMAL));

        sysNoticeMapper.insert(entity);
    }

    /**
     * 修改公告
     *
     * @param dto 公告信息
     */
    @Override
    public void updateNotice(SysNoticeUpdateDto dto) {
        this.validateNoticeExists(dto.getId());

        SysNotice entity = sysNoticeConverter.toEntity(dto);

        sysNoticeMapper.update(entity);
    }

    /**
     * 批量删除公告
     *
     * @param noticeIds 需要删除的公告ID
     */
    @Override
    public void deleteNotice(List<Long> noticeIds) {
        sysNoticeReadService.deleteByNoticeIds(noticeIds.toArray(new Long[0]));

        sysNoticeMapper.deleteBatchByIds(noticeIds);
    }

    /**
     * 校验公告是否存在
     *
     * @param noticeId 公告ID
     * @return 公告信息
     */
    private SysNotice validateNoticeExists(Long noticeId) {
        SysNotice notice = sysNoticeMapper.selectOneById(noticeId);
        if (Objects.isNull(notice)) {
            throw new ServiceException("公告不存在");
        }
        return notice;
    }

}
