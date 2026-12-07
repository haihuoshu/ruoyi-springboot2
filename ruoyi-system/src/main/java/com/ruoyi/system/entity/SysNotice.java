package com.ruoyi.system.entity;

import com.mybatisflex.annotation.Table;
import com.ruoyi.framework.mybatis.BaseEntity;
import com.ruoyi.framework.mybatis.UpdateOnDuplicate;
import lombok.Data;

/**
 * 通知公告表
 *
 * @author haihuoshu
 */
@Table(value = "sys_notice")
@Data
public class SysNotice extends BaseEntity {

    /**
     * 公告标题
     */
    @UpdateOnDuplicate
    private String noticeTitle;
    /**
     * 公告类型（1通知 2公告）
     */
    @UpdateOnDuplicate
    private String noticeType;
    /**
     * 公告内容
     */
    @UpdateOnDuplicate
    private String noticeContent;
    /**
     * 公告状态（0正常 1关闭）
     */
    @UpdateOnDuplicate
    private String status;
    /**
     * 备注
     */
    @UpdateOnDuplicate
    private String remark;

}
