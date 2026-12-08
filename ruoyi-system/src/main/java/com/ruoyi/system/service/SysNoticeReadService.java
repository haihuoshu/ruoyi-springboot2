package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.query.SysNoticeReadUserQuery;
import com.ruoyi.system.vo.SysNoticeReadUserVo;
import com.ruoyi.system.vo.SysNoticeVo;

import java.util.List;

/**
 * 公告已读记录 服务层
 *
 * @author haihuoshu
 */
public interface SysNoticeReadService {

    /**
     * 标记已读（幂等，重复调用不报错且保留首次阅读时间）
     *
     * @param noticeId 公告ID
     * @param userId   用户ID
     */
    void markRead(Long noticeId, Long userId);

    /**
     * 批量标记已读（幂等）
     *
     * @param userId    用户ID
     * @param noticeIds 公告ID列表
     */
    void markReadBatch(Long userId, List<Long> noticeIds);

    /**
     * 查询某用户未读公告数量
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    long selectUnreadCount(Long userId);

    /**
     * 查询公告列表并标记当前用户已读状态（用于首页展示）
     *
     * @param userId 用户ID
     * @param limit  最多返回条数
     * @return 带 isRead 标记的公告列表
     */
    List<SysNoticeVo> listNoticeWithReadStatus(Long userId, int limit);

    /**
     * 分页查询已阅读某公告的用户列表
     *
     * @param query 已读用户查询参数
     * @return 已读用户分页对象
     */
    Page<SysNoticeReadUserVo> pageReadUsers(SysNoticeReadUserQuery query);

    /**
     * 删除公告时清理对应已读记录
     *
     * @param noticeIds 公告ID列表
     */
    void deleteByNoticeIds(List<Long> noticeIds);

}