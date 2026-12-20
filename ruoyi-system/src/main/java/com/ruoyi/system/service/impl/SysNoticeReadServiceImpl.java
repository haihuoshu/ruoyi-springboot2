package com.ruoyi.system.service.impl;

import com.github.haihuoshu.framework.mybatis.KeyGeneratorUtils;
import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.entity.SysNoticeRead;
import com.ruoyi.system.mapper.SysNoticeReadMapper;
import com.ruoyi.system.query.SysNoticeReadUserQuery;
import com.ruoyi.system.service.SysNoticeReadService;
import com.ruoyi.system.vo.SysNoticeReadUserVo;
import com.ruoyi.system.vo.SysNoticeVo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 公告已读记录 服务层实现
 *
 * @author haihuoshu
 */
@Service
public class SysNoticeReadServiceImpl implements SysNoticeReadService {

    @Resource
    private SysNoticeReadMapper noticeReadMapper;

    /**
     * 标记已读（幂等）
     *
     * @param noticeId 公告ID
     * @param userId   用户ID
     */
    @Override
    public void markRead(Long noticeId, Long userId) {
        noticeReadMapper.insertOnDuplicateKeyUpdate(this.buildRead(noticeId, userId));
    }

    /**
     * 批量标记已读（幂等）
     *
     * @param userId    用户ID
     * @param noticeIds 公告ID列表
     */
    @Override
    public void markReadBatch(Long userId, List<Long> noticeIds) {
        if (CollectionUtils.isEmpty(noticeIds)) {
            return;
        }
        List<SysNoticeRead> records = noticeIds.stream()
                .map(noticeId -> this.buildRead(noticeId, userId))
                .collect(Collectors.toList());
        noticeReadMapper.insertOnDuplicateKeyUpdate(records);
    }

    /**
     * 查询某用户未读公告数量
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    @Override
    public long selectUnreadCount(Long userId) {
        return noticeReadMapper.selectUnreadCount(userId);
    }

    /**
     * 查询公告列表并标记当前用户已读状态
     *
     * @param userId 用户ID
     * @param limit  最多返回条数
     * @return 带 isRead 标记的公告列表
     */
    @Override
    public List<SysNoticeVo> listNoticeWithReadStatus(Long userId, int limit) {
        return noticeReadMapper.selectNoticeListWithReadStatus(userId, limit);
    }

    /**
     * 分页查询已阅读某公告的用户列表
     *
     * @param query 已读用户查询参数
     * @return 已读用户分页对象
     */
    @Override
    public Page<SysNoticeReadUserVo> pageReadUsers(SysNoticeReadUserQuery query) {
        return noticeReadMapper.selectReadUserPage(query);
    }

    /**
     * 删除公告时清理对应已读记录
     *
     * @param noticeIds 公告ID列表
     */
    @Override
    public void deleteByNoticeIds(List<Long> noticeIds) {
        noticeReadMapper.deleteByNoticeIds(noticeIds);
    }

    /**
     * 构建已读记录
     * <p>
     * 插入走 insertOnDuplicateKeyUpdate（唯一键冲突时保持原记录），该语句不经过 Flex 主键生成器，
     * 故主键与阅读时间在此显式填充。
     *
     * @param noticeId 公告ID
     * @param userId   用户ID
     * @return 已读记录
     */
    private SysNoticeRead buildRead(Long noticeId, Long userId) {
        SysNoticeRead record = new SysNoticeRead();
        record.setId(KeyGeneratorUtils.flexId());
        record.setNoticeId(noticeId);
        record.setUserId(userId);
        record.setReadTime(LocalDateTime.now());
        return record;
    }

}