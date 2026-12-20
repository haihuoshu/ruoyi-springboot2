package com.ruoyi.system.entity;

import com.github.haihuoshu.framework.mybatis.UpdateOnDuplicate;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.keygen.KeyGenerators;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公告已读记录表
 * <p>
 * 已读记录为用户阅读行为流水，无创建人/更新人等审计语义，故不继承 BaseEntity，仅使用雪花主键。
 * noticeId 标记 {@link UpdateOnDuplicate}：唯一键 uk_user_notice 冲突时以原值回写（等价 insert ignore），
 * 保证重复标记已读不报错、且保留首次阅读时间。
 *
 * @author haihuoshu
 */
@Table(value = "sys_notice_read")
@Data
public class SysNoticeRead implements Serializable {

    /**
     * 已读主键
     */
    @Id(keyType = KeyType.Generator, value = KeyGenerators.flexId)
    private Long id;

    /**
     * 公告ID
     */
    @UpdateOnDuplicate
    private Long noticeId;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

}